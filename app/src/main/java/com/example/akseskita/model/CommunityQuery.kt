package com.example.akseskita.model

import kotlinx.serialization.Serializable

val communityCategories = linkedMapOf("general_inclusion" to "Umum & Inklusi", "physical_disability" to "Disabilitas Fisik", "visual_disability" to "Disabilitas Netra", "hearing_disability" to "Disabilitas Rungu", "education" to "Pendidikan", "career" to "Karier & Pekerjaan", "peer_support" to "Dukungan & Berbagi", "other" to "Lainnya")
@Serializable data class CommunityUpdate(val name: String, val description: String, val category: String)
data class CommunityQuery(val search: String = "", val category: String = "", val mine: Boolean = false, val sort: String = "Terbaru")
