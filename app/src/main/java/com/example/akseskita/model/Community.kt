package com.example.akseskita.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Community(
    val id: String,
    // null bila akun pembuat sudah dihapus (kolom DB: ON DELETE SET NULL)
    @SerialName("created_by") val createdBy: String? = null,
    val name: String,
    val description: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    val category: String = "general_inclusion"
)
