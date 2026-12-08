package com.example.akseskita.data

import com.example.akseskita.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

/**
 * Satu-satunya tempat membuat Supabase Client (dipakai bersama oleh semua Repository).
 * URL dan key dibaca dari local.properties lewat BuildConfig, tidak ditulis di kode.
 *
 * Selama SUPABASE_URL / SUPABASE_KEY kosong, aplikasi tetap bisa berjalan (Tahap 1),
 * tetapi memanggil [client] akan melempar error yang jelas.
 */
object SupabaseProvider {
    private val url: String = BuildConfig.SUPABASE_URL
    private val key: String = BuildConfig.SUPABASE_KEY

    val isConfigured: Boolean
        get() = url.isNotBlank() && key.isNotBlank()

    val client: SupabaseClient by lazy {
        check(isConfigured) {
            "Supabase belum dikonfigurasi. Isi SUPABASE_URL dan SUPABASE_KEY di local.properties."
        }
        createSupabaseClient(supabaseUrl = url, supabaseKey = key) {
            install(Auth)
            install(Postgrest)
            install(Storage)
            install(Realtime)
        }
    }
}
