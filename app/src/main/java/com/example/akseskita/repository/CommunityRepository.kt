package com.example.akseskita.repository

import com.example.akseskita.data.SupabaseProvider
import com.example.akseskita.model.*
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.realtime.*
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.UUID
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class CommunityRepository {
    private val client get() = SupabaseProvider.client
    fun uid() = client.auth.currentUserOrNull()?.id ?: error("Silakan login kembali.")
    suspend fun list(q: CommunityQuery, offset: Int): List<CommunityOverview> = client.from("ak_community_overview").select {
        filter {
            eq("is_member", q.mine)
            if (q.category.isNotEmpty()) eq("category", q.category)
            val term = q.search.replace(Regex("[^\\p{L}\\p{N} ]"), " ").trim().take(80)
            if (term.isNotEmpty()) or { ilike("name", "%$term%"); ilike("description", "%$term%") }
        }
        when(q.sort) {
            "Nama A–Z" -> order("name", Order.ASCENDING)
            "Terlama" -> order("created_at", Order.ASCENDING)
            "Anggota terbanyak" -> order("member_count", Order.DESCENDING)
            else -> order("created_at", Order.DESCENDING)
        }
        order("id", Order.ASCENDING)
        range(offset.toLong(), (offset+9).toLong())
    }.decodeList<CommunityOverview>()
    suspend fun detail(id: String) = client.from("ak_community_overview").select { filter { eq("id", id) } }.decodeSingleOrNull<CommunityOverview>() ?: error("Komunitas tidak ditemukan.")
    suspend fun create(name: String, description: String, category: String): String = client.from("communities").insert(CommunityInsert(name = name, description = description, category = category)) { select() }.decodeSingle<Community>().id
    suspend fun edit(id: String, name: String, description: String, category: String) {
        client.from("communities").update(CommunityUpdate(name,description,category)) { filter { eq("id", id) }; select() }.decodeSingleOrNull<Community>() ?: error("Tidak memiliki izin edit.")
    }
    suspend fun join(id: String) { client.from("community_members").insert(CommunityMemberInsert(id)) }
    suspend fun leave(id: String) {
        val user = uid()
        val rows = client.from("community_members").delete { filter { eq("community_id", id); eq("user_id", user) }; select() }.decodeList<CommunityMember>()
        check(rows.isNotEmpty()) { "Tidak dapat keluar dari komunitas." }
    }
    suspend fun messages(id: String, offset: Int = 0, limit: Int = 30): List<Message> {
        check(detail(id).isMember) { "Bergabung dahulu untuk membaca pesan." }
        return client.from("messages").select { filter { eq("community_id", id) }; order("created_at", Order.DESCENDING); order("id", Order.DESCENDING); range(offset.toLong(), (offset+limit-1).toLong()) }.decodeList<Message>()
    }
    suspend fun send(id: String, text: String) { client.from("messages").insert(MessageInsert(id,text)) }
    suspend fun deleteMessage(id: String) { client.postgrest.rpc("ak_delete_message", buildJsonObject { put("p_id",id) }) }
    suspend fun watch(id: String, changed: suspend () -> Unit): Unit = coroutineScope {
        check(detail(id).isMember)
        val channel = client.realtime.channel("ak-chat-$id-${UUID.randomUUID()}")
        try {
            val inserts = channel.postgresChangeFlow<PostgresAction.Insert>("public") { table = "messages"; filter("community_id", FilterOperator.EQ, id) }
            val updates = channel.postgresChangeFlow<PostgresAction.Update>("public") { table = "messages"; filter("community_id", FilterOperator.EQ, id) }
            val a = launch(start = CoroutineStart.UNDISPATCHED) { inserts.collect { changed() } }
            val b = launch(start = CoroutineStart.UNDISPATCHED) { updates.collect { changed() } }
            try { channel.subscribe(); awaitCancellation() } finally { a.cancel(); b.cancel() }
        } finally { withContext(NonCancellable) { client.realtime.removeChannel(channel) } }
    }
    suspend fun names(ids: List<String>): Map<String,String> {
        if(ids.isEmpty()) return emptyMap()
        return client.from("profiles").select(columns=Columns.list("id","name")) { filter { isIn("id", ids.distinct()) } }.decodeList<Profile>().associate { it.id to (it.name ?: "Anggota AksesKita") }
    }
}
