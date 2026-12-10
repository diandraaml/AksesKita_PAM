package com.example.akseskita.viewmodel

import android.net.Uri
import com.example.akseskita.model.FacilityType
import com.example.akseskita.model.PlaceCategory

enum class PlaceFormMode { Add, Edit }

enum class PlaceFormField { Image, Name, Category, Address, Description, Facilities, Notes }

data class PlaceFormErrors(
    val image: String? = null,
    val name: String? = null,
    val category: String? = null,
    val address: String? = null,
    val description: String? = null,
    val facilities: String? = null,
    val notes: String? = null
) {
    val hasError: Boolean
        get() = listOf(image, name, category, address, description, facilities, notes).any { it != null }

    fun clear(field: PlaceFormField): PlaceFormErrors = when (field) {
        PlaceFormField.Image -> copy(image = null)
        PlaceFormField.Name -> copy(name = null)
        PlaceFormField.Category -> copy(category = null)
        PlaceFormField.Address -> copy(address = null)
        PlaceFormField.Description -> copy(description = null)
        PlaceFormField.Facilities -> copy(facilities = null)
        PlaceFormField.Notes -> copy(notes = null)
    }
}

data class PlaceFormUiState(
    val mode: PlaceFormMode = PlaceFormMode.Add,

    // Khusus mode Edit
    val isLoadingInitial: Boolean = false,
    /** Tempat tidak dapat dimuat / bukan milik pengguna; form tidak ditampilkan. */
    val loadError: String? = null,

    // Isian form
    val name: String = "",
    val category: PlaceCategory? = null,
    val address: String = "",
    val description: String = "",
    val accessibilityNotes: String = "",
    /** null = belum diketahui, true = tersedia, false = tidak tersedia. */
    val facilities: Map<FacilityType, Boolean?> = FacilityType.entries.associateWith { null },
    /** Foto baru dari Photo Picker (belum di-upload). */
    val selectedImageUri: Uri? = null,
    /** Foto yang sudah tersimpan (mode Edit). */
    val existingImageUrl: String? = null,
    val isCheckingImage: Boolean = false,

    // Proses simpan
    val fieldErrors: PlaceFormErrors = PlaceFormErrors(),
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    /** Terisi ID tempat setelah berhasil disimpan (event sekali pakai). */
    val savedPlaceId: String? = null
) {
    val hasImage: Boolean
        get() = selectedImageUri != null || !existingImageUrl.isNullOrBlank()

    val isFormEnabled: Boolean
        get() = !isSubmitting && !isLoadingInitial && loadError == null
}
