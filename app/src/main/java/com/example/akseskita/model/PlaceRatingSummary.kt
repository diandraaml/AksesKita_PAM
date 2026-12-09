package com.example.akseskita.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Baris dari view place_rating_summary (dihitung dari tabel reviews). Tempat tanpa ulasan tidak punya baris. */
@Serializable
data class PlaceRatingSummary(
    @SerialName("place_id") val placeId: String,
    @SerialName("review_count") val reviewCount: Int,
    @SerialName("average_rating") val averageRating: Double
)
