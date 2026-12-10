package com.example.akseskita.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Model KHUSUS UPDATE tabel places (hanya kolom yang boleh diubah pemilik).
 *
 * Sengaja TANPA nilai default: serializer Supabase tidak mengirim properti yang sama dengan
 * nilai default-nya, sehingga perubahan fasilitas kembali ke "belum diketahui" (null) tidak
 * akan tersimpan bila properti diberi default null. Tanpa default, null dikirim eksplisit.
 * user_id, id, created_at tidak pernah dikirim; updated_at diisi trigger database.
 */
@Serializable
data class PlaceUpdate(
    val name: String,
    val category: String,
    val address: String,
    val description: String?,
    @SerialName("image_url") val imageUrl: String?,
    @SerialName("wheelchair_ramp") val wheelchairRamp: Boolean?,
    @SerialName("accessible_lift") val accessibleLift: Boolean?,
    @SerialName("accessible_toilet") val accessibleToilet: Boolean?,
    @SerialName("wide_entrance") val wideEntrance: Boolean?,
    @SerialName("guiding_block") val guidingBlock: Boolean?,
    @SerialName("priority_parking") val priorityParking: Boolean?,
    @SerialName("braille_info") val brailleInfo: Boolean?,
    @SerialName("hearing_support") val hearingSupport: Boolean?,
    @SerialName("accessibility_notes") val accessibilityNotes: String?
)
