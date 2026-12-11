package com.example.akseskita.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaceInsert(
    val name: String,
    val category: String,   // gunakan PlaceCategory.key
    val address: String,
    val description: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    // null = belum diketahui, true = tersedia, false = tidak tersedia
    @SerialName("wheelchair_ramp") val wheelchairRamp: Boolean? = null,
    @SerialName("accessible_lift") val accessibleLift: Boolean? = null,
    @SerialName("accessible_toilet") val accessibleToilet: Boolean? = null,
    @SerialName("wide_entrance") val wideEntrance: Boolean? = null,
    @SerialName("guiding_block") val guidingBlock: Boolean? = null,
    @SerialName("priority_parking") val priorityParking: Boolean? = null,
    // Kolom tambahan Direktori Tempat (lihat PLACES_SCHEMA.sql)
    @SerialName("braille_info") val brailleInfo: Boolean? = null,
    @SerialName("hearing_support") val hearingSupport: Boolean? = null,
    @SerialName("accessibility_notes") val accessibilityNotes: String? = null
)

@Serializable
data class ReviewInsert(
    @SerialName("place_id") val placeId: String,
    val rating: Int,        // 1..5
    val comment: String? = null
)

@Serializable
data class CommunityInsert(
    val name: String,
    val category: String = "general_inclusion",
    val description: String? = null,
    @SerialName("image_url") val imageUrl: String? = null
)

/** Bergabung ke komunitas (user_id diisi database dari akun yang login). */
@Serializable
data class CommunityMemberInsert(
    @SerialName("community_id") val communityId: String
)

@Serializable
data class MessageInsert(
    @SerialName("community_id") val communityId: String,
    val message: String     // 1..1000 karakter
)
