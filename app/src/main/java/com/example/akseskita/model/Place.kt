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
    @SerialName("braille_info") val brailleInfo: Boolean? = null,
    @SerialName("hearing_support") val hearingSupport: Boolean? = null,
    @SerialName("accessibility_notes") val accessibilityNotes: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

/**
 * Kategori tempat. [key] adalah nilai yang disimpan di kolom places.category (JANGAN diubah,
 * karena data lama memakai key ini). [selectable] = false berarti kategori lama yang masih
 * ditampilkan bila ada di database, tetapi tidak lagi ditawarkan di form maupun filter.
 */
enum class PlaceCategory(val key: String, val label: String, val selectable: Boolean = true) {
    CAFE_RESTAURANT("cafe_restaurant", "Restoran & Kafe"),
    EDUCATION_FACILITY("education_facility", "Pendidikan"),
    HEALTH_FACILITY("health_facility", "Kesehatan"),
    SHOPPING_CENTER("shopping_center", "Pusat Perbelanjaan"),
    TRANSPORTATION("transportation", "Transportasi"),
    PUBLIC_SPACE("public_space", "Ruang Publik"),
    OFFICE("office", "Perkantoran"),
    OTHER("other", "Lainnya"),

    // Kategori dari skema awal; dipertahankan agar data lama tetap berlabel benar.
    TOURIST_ATTRACTION("tourist_attraction", "Tempat Wisata", selectable = false);

    companion object {
        val selectableEntries: List<PlaceCategory>
            get() = entries.filter { it.selectable }

        fun fromKey(key: String?): PlaceCategory? = entries.firstOrNull { it.key == key }

        fun labelOf(key: String): String = fromKey(key)?.label ?: key
    }
}

enum class FacilityStatus(val label: String) {
    AVAILABLE("Tersedia"),
    UNAVAILABLE("Tidak tersedia"),
    UNKNOWN("Belum diketahui")
}

/**
 * Jenis fasilitas aksesibilitas. [column] = nama kolom boolean di tabel places
 * (dipakai repository untuk filter). Urutan enum = urutan tampil di UI.
 */
enum class FacilityType(val label: String, val shortLabel: String, val column: String) {
    WHEELCHAIR_RAMP("Ramp atau jalur kursi roda", "Ramp", "wheelchair_ramp"),
    ACCESSIBLE_TOILET("Toilet aksesibel", "Toilet", "accessible_toilet"),
    ACCESSIBLE_LIFT("Lift aksesibel", "Lift", "accessible_lift"),
    PRIORITY_PARKING("Parkir disabilitas", "Parkir", "priority_parking"),
    WIDE_ENTRANCE("Pintu masuk ramah kursi roda", "Pintu masuk", "wide_entrance"),
    GUIDING_BLOCK("Jalur pemandu (guiding block)", "Guiding block", "guiding_block"),
    BRAILLE_INFO("Informasi Braille", "Braille", "braille_info"),
    HEARING_SUPPORT("Bantuan disabilitas pendengaran", "Bantuan dengar", "hearing_support")
}

data class FacilityInfo(val type: FacilityType, val status: FacilityStatus)

fun Boolean?.toFacilityStatus(): FacilityStatus = when (this) {
    true -> FacilityStatus.AVAILABLE
    false -> FacilityStatus.UNAVAILABLE
    null -> FacilityStatus.UNKNOWN
}

/** Nilai mentah kolom fasilitas (true/false/null) untuk satu [type]. */
fun Place.facilityValue(type: FacilityType): Boolean? = when (type) {
    FacilityType.WHEELCHAIR_RAMP -> wheelchairRamp
    FacilityType.ACCESSIBLE_TOILET -> accessibleToilet
    FacilityType.ACCESSIBLE_LIFT -> accessibleLift
    FacilityType.PRIORITY_PARKING -> priorityParking
    FacilityType.WIDE_ENTRANCE -> wideEntrance
    FacilityType.GUIDING_BLOCK -> guidingBlock
    FacilityType.BRAILLE_INFO -> brailleInfo
    FacilityType.HEARING_SUPPORT -> hearingSupport
}

fun Place.facilities(): List<FacilityInfo> =
    FacilityType.entries.map { FacilityInfo(it, facilityValue(it).toFacilityStatus()) }

/** Seluruh nilai fasilitas dalam bentuk map (dipakai form edit). */
fun Place.facilityMap(): Map<FacilityType, Boolean?> =
    FacilityType.entries.associateWith { facilityValue(it) }
