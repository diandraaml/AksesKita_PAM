package com.example.akseskita.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Place(
    val id: String,
    // null bila akun pembuat sudah dihapus (kolom DB: ON DELETE SET NULL)
    @SerialName("user_id") val userId: String? = null,
    val name: String,
    val category: String,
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
    @SerialName("created_at") val createdAt: String? = null
)

enum class PlaceCategory(val key: String, val label: String) {
    CAFE_RESTAURANT("cafe_restaurant", "Kafe dan restoran"),
    SHOPPING_CENTER("shopping_center", "Pusat perbelanjaan"),
    HEALTH_FACILITY("health_facility", "Fasilitas kesehatan"),
    EDUCATION_FACILITY("education_facility", "Fasilitas pendidikan"),
    PUBLIC_SPACE("public_space", "Ruang publik"),
    TOURIST_ATTRACTION("tourist_attraction", "Tempat wisata");

    companion object {
        fun labelOf(key: String): String =
            entries.firstOrNull { it.key == key }?.label ?: key
    }
}

enum class FacilityStatus(val label: String) {
    AVAILABLE("Tersedia"),
    UNAVAILABLE("Tidak tersedia"),
    UNKNOWN("Belum diketahui")
}

enum class FacilityType(val label: String, val shortLabel: String) {
    WHEELCHAIR_RAMP("Ramp kursi roda", "Ramp"),
    ACCESSIBLE_LIFT("Lift aksesibel", "Lift"),
    ACCESSIBLE_TOILET("Toilet aksesibel", "Toilet"),
    WIDE_ENTRANCE("Pintu masuk lebar", "Pintu lebar"),
    GUIDING_BLOCK("Guiding block", "Guiding block"),
    PRIORITY_PARKING("Parkir prioritas", "Parkir")
}

data class FacilityInfo(val type: FacilityType, val status: FacilityStatus)

fun Boolean?.toFacilityStatus(): FacilityStatus = when (this) {
    true -> FacilityStatus.AVAILABLE
    false -> FacilityStatus.UNAVAILABLE
    null -> FacilityStatus.UNKNOWN
}

fun Place.facilities(): List<FacilityInfo> = listOf(
    FacilityInfo(FacilityType.WHEELCHAIR_RAMP, wheelchairRamp.toFacilityStatus()),
    FacilityInfo(FacilityType.ACCESSIBLE_LIFT, accessibleLift.toFacilityStatus()),
    FacilityInfo(FacilityType.ACCESSIBLE_TOILET, accessibleToilet.toFacilityStatus()),
    FacilityInfo(FacilityType.WIDE_ENTRANCE, wideEntrance.toFacilityStatus()),
    FacilityInfo(FacilityType.GUIDING_BLOCK, guidingBlock.toFacilityStatus()),
    FacilityInfo(FacilityType.PRIORITY_PARKING, priorityParking.toFacilityStatus())
)
