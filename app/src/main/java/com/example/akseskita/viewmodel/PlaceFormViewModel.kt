package com.example.akseskita.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.akseskita.data.LocalImageReader
import com.example.akseskita.model.FacilityType
import com.example.akseskita.model.Place
import com.example.akseskita.model.PlaceCategory
import com.example.akseskita.model.PlaceImageUpload
import com.example.akseskita.model.PlaceInput
import com.example.akseskita.model.facilityMap
import com.example.akseskita.repository.PlaceException
import com.example.akseskita.repository.PlaceRepository
import com.example.akseskita.repository.PlaceRepositoryProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel form tempat untuk mode Tambah ([placeId] = null) dan Edit ([placeId] terisi).
 * Menangani validasi, pembacaan foto, upload, serta pencegahan double submission.
 */
class PlaceFormViewModel(
    private val placeId: String?,
    private val repository: PlaceRepository,
    private val imageReader: LocalImageReader
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PlaceFormUiState(
            mode = if (placeId == null) PlaceFormMode.Add else PlaceFormMode.Edit,
            isLoadingInitial = placeId != null
        )
    )
    val uiState: StateFlow<PlaceFormUiState> = _uiState.asStateFlow()

    /** Data asli (mode Edit). */
    private var original: Place? = null
    private var imageCheckJob: Job? = null

    init {
        if (placeId != null) loadForEdit(placeId)
    }

    // ------------------------------------------------------------------ mode Edit

    fun retryLoad() {
        placeId?.let { loadForEdit(it) }
    }

    private fun loadForEdit(id: String) {
        _uiState.update { it.copy(isLoadingInitial = true, loadError = null) }
        viewModelScope.launch {
            repository.getPlaceById(id)
                .onSuccess { place ->
                    when {
                        place == null -> _uiState.update {
                            it.copy(isLoadingInitial = false, loadError = "Tempat tidak ditemukan atau sudah dihapus.")
                        }
                        place.userId == null || place.userId != repository.currentUserId() ->
                            _uiState.update {
                                it.copy(
                                    isLoadingInitial = false,
                                    loadError = "Hanya kontributor yang menambahkan tempat ini yang dapat mengubahnya."
                                )
                            }
                        else -> {
                            original = place
                            _uiState.update {
                                it.copy(
                                    isLoadingInitial = false,
                                    name = place.name,
                                    category = PlaceCategory.fromKey(place.category),
                                    address = place.address,
                                    description = place.description.orEmpty(),
                                    accessibilityNotes = place.accessibilityNotes.orEmpty(),
                                    facilities = place.facilityMap(),
                                    existingImageUrl = place.imageUrl
                                )
                            }
                        }
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoadingInitial = false, loadError = error.toUserMessage()) }
                }
        }
    }

    // ------------------------------------------------------------------ input

    fun onNameChange(value: String) = updateField(PlaceFormField.Name) {
        it.copy(name = value.take(PlaceFormValidator.NAME_MAX + 20))
    }

    fun onCategoryChange(value: PlaceCategory) = updateField(PlaceFormField.Category) {
        it.copy(category = value)
    }

    fun onAddressChange(value: String) = updateField(PlaceFormField.Address) {
        it.copy(address = value.take(PlaceFormValidator.ADDRESS_MAX + 20))
    }

    fun onDescriptionChange(value: String) = updateField(PlaceFormField.Description) {
        it.copy(description = value.take(PlaceFormValidator.DESCRIPTION_MAX + 50))
    }

    fun onNotesChange(value: String) = updateField(PlaceFormField.Notes) {
        it.copy(accessibilityNotes = value.take(PlaceFormValidator.NOTES_MAX + 50))
    }

    fun onFacilityChange(type: FacilityType, value: Boolean?) = updateField(PlaceFormField.Facilities) {
        it.copy(facilities = it.facilities + (type to value))
    }

    /** Hasil Photo Picker. null = pengguna membatalkan. */
    fun onImagePicked(uri: Uri?) {
        if (uri == null || _uiState.value.isSubmitting) return
        imageCheckJob?.cancel()
        _uiState.update { it.copy(isCheckingImage = true, submitError = null) }
        imageCheckJob = viewModelScope.launch {
            val error = imageReader.inspect(uri)
            _uiState.update {
                if (error == null) {
                    it.copy(
                        isCheckingImage = false,
                        selectedImageUri = uri,
                        fieldErrors = it.fieldErrors.clear(PlaceFormField.Image)
                    )
                } else {
                    it.copy(isCheckingImage = false, fieldErrors = it.fieldErrors.copy(image = error))
                }
            }
        }
    }

    /** Membatalkan foto baru (mode Edit kembali ke foto lama). */
    fun onImageCleared() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(selectedImageUri = null) }
    }

    private inline fun updateField(field: PlaceFormField, transform: (PlaceFormUiState) -> PlaceFormUiState) {
        if (_uiState.value.isSubmitting) return
        _uiState.update {
            transform(it).copy(fieldErrors = it.fieldErrors.clear(field), submitError = null)
        }
    }

    // ------------------------------------------------------------------ simpan

    fun submit() {
        val state = _uiState.value
        // Cegah double submission dan submit sebelum data Edit siap.
        if (state.isSubmitting || state.isCheckingImage || !state.isFormEnabled) return

        val errors = PlaceFormValidator.validate(state)
        if (errors.hasError) {
            _uiState.update {
                it.copy(fieldErrors = errors, submitError = "Periksa kembali isian yang ditandai.")
            }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, submitError = null, fieldErrors = PlaceFormErrors()) }

        viewModelScope.launch {
            val newImage: PlaceImageUpload? = when (val uri = state.selectedImageUri) {
                null -> null
                else -> when (val read = imageReader.read(uri)) {
                    is LocalImageReader.Result.Valid -> read.image
                    is LocalImageReader.Result.Invalid -> {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                fieldErrors = it.fieldErrors.copy(image = read.message),
                                submitError = read.message
                            )
                        }
                        return@launch
                    }
                }
            }

            val input = PlaceInput(
                name = state.name.trim(),
                category = state.category!!,
                address = state.address.trim(),
                description = state.description.trim(),
                accessibilityNotes = state.accessibilityNotes.trim().ifEmpty { null },
                facilities = state.facilities
            )

            val result = when (state.mode) {
                PlaceFormMode.Add -> {
                    if (newImage == null) {
                        _uiState.update {
                            it.copy(isSubmitting = false, fieldErrors = it.fieldErrors.copy(image = "Foto tempat wajib dipilih."))
                        }
                        return@launch
                    }
                    repository.addPlace(input, newImage)
                }
                PlaceFormMode.Edit -> {
                    val base = original ?: run {
                        _uiState.update { it.copy(isSubmitting = false, submitError = GENERIC_ERROR) }
                        return@launch
                    }
                    repository.updatePlace(base, input, newImage)
                }
            }

            result
                .onSuccess { saved ->
                    original = saved
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            savedPlaceId = saved.id,
                            selectedImageUri = null,
                            existingImageUrl = saved.imageUrl
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isSubmitting = false, submitError = error.toUserMessage()) }
                }
        }
    }

    fun onSavedHandled() {
        _uiState.update { it.copy(savedPlaceId = null) }
    }

    private fun Throwable.toUserMessage(): String = (this as? PlaceException)?.message ?: GENERIC_ERROR

    companion object {
        private const val GENERIC_ERROR = "Terjadi kendala. Periksa koneksi internet lalu coba lagi."

        /** [placeId] null = mode Tambah. */
        fun factory(placeId: String?): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                PlaceFormViewModel(
                    placeId = placeId,
                    repository = PlaceRepositoryProvider.repository,
                    imageReader = LocalImageReader(application.contentResolver)
                )
            }
        }
    }
}
