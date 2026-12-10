package com.example.akseskita.model

/**
 * Data form tempat yang sudah tervalidasi (bebas dari detail Supabase).
 * Dibuat oleh PlaceFormViewModel lalu diubah repository menjadi [PlaceInsert] / [PlaceUpdate].
 */
data class PlaceInput(
    val name: String,
    val category: PlaceCategory,
    val address: String,
    val description: String,
    val accessibilityNotes: String?,
    val facilities: Map<FacilityType, Boolean?>
)

/** Berkas gambar yang siap di-upload ke Supabase Storage. */
class PlaceImageUpload(
    val bytes: ByteArray,
    val mimeType: String,
    val extension: String
)

fun PlaceInput.toInsert(imageUrl: String): PlaceInsert = PlaceInsert(
    name = name,
    category = category.key,
    address = address,
    description = description,
    imageUrl = imageUrl,
    wheelchairRamp = facilities[FacilityType.WHEELCHAIR_RAMP],
    accessibleLift = facilities[FacilityType.ACCESSIBLE_LIFT],
    accessibleToilet = facilities[FacilityType.ACCESSIBLE_TOILET],
    wideEntrance = facilities[FacilityType.WIDE_ENTRANCE],
    guidingBlock = facilities[FacilityType.GUIDING_BLOCK],
    priorityParking = facilities[FacilityType.PRIORITY_PARKING],
    brailleInfo = facilities[FacilityType.BRAILLE_INFO],
    hearingSupport = facilities[FacilityType.HEARING_SUPPORT],
    accessibilityNotes = accessibilityNotes
)

fun PlaceInput.toUpdate(imageUrl: String?): PlaceUpdate = PlaceUpdate(
    name = name,
    category = category.key,
    address = address,
    description = description,
    imageUrl = imageUrl,
    wheelchairRamp = facilities[FacilityType.WHEELCHAIR_RAMP],
    accessibleLift = facilities[FacilityType.ACCESSIBLE_LIFT],
    accessibleToilet = facilities[FacilityType.ACCESSIBLE_TOILET],
    wideEntrance = facilities[FacilityType.WIDE_ENTRANCE],
    guidingBlock = facilities[FacilityType.GUIDING_BLOCK],
    priorityParking = facilities[FacilityType.PRIORITY_PARKING],
    brailleInfo = facilities[FacilityType.BRAILLE_INFO],
    hearingSupport = facilities[FacilityType.HEARING_SUPPORT],
    accessibilityNotes = accessibilityNotes
)
