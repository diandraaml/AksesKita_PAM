package com.example.akseskita.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Baris dari view community_overview: data komunitas + jumlah anggota + apakah pengguna
 * yang sedang login adalah anggota. Dipakai untuk daftar komunitas dan tab "Komunitas Saya"
 * (filter is_member = true) / "Jelajahi" (is_member = false).
 */
@Serializable
data class CommunityOverview(
    val id: String,
    @SerialName("created_by") val createdBy: String? = null,
    val name: String,
    val description: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("member_count") val memberCount: Int = 0,
    @SerialName("is_member") val isMember: Boolean = false,
    val category: String = "general_inclusion"
) {
    /** Untuk CommunityCard (menerima Community + memberCount + isMember). */
    fun toCommunity() = Community(
        id = id,
        createdBy = createdBy,
        name = name,
        description = description,
        imageUrl = imageUrl,
        createdAt = createdAt,
        category = category
    )
}
