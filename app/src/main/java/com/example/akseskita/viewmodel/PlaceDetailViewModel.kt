package com.example.akseskita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.akseskita.model.Place
import com.example.akseskita.repository.PlaceChange
import com.example.akseskita.repository.PlaceException
import com.example.akseskita.repository.PlaceRepository
import com.example.akseskita.repository.PlaceRepositoryProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlaceDetailUiState(
    val isLoading: Boolean = true,
    val place: Place? = null,
    /** null = nama tidak dapat dibaca (UI memakai teks umum). */
    val contributorName: String? = null,
    val isOwner: Boolean = false,
    val notFound: Boolean = false,
    val errorMessage: String? = null,
    val isDeleting: Boolean = false,
    val deleteError: String? = null,
    /** true setelah tempat berhasil dihapus; UI kembali ke daftar. */
    val isDeleted: Boolean = false
)

class PlaceDetailViewModel(
    private val placeId: String,
    private val repository: PlaceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaceDetailUiState())
    val uiState: StateFlow<PlaceDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
        // Setelah halaman Edit menyimpan perubahan, detail memuat data terbaru.
        viewModelScope.launch {
            repository.changes.collect { change ->
                if (change is PlaceChange.Saved && change.placeId == placeId) load(showLoading = false)
            }
        }
    }

    fun retry() = load()

    private fun load(showLoading: Boolean = true) {
        loadJob?.cancel()
        if (showLoading) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, notFound = false) }
        }
        loadJob = viewModelScope.launch {
            repository.getPlaceById(placeId)
                .onSuccess { place ->
                    if (place == null) {
                        _uiState.update { it.copy(isLoading = false, place = null, notFound = true) }
                        return@onSuccess
                    }
                    val currentUserId = repository.currentUserId()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            place = place,
                            notFound = false,
                            errorMessage = null,
                            isOwner = place.userId != null && place.userId == currentUserId
                        )
                    }
                    loadContributor(place, currentUserId)
                }
                .onFailure { error ->
                    _uiState.update {
                        // Jika data lama sudah tampil, cukup pertahankan; jika belum, tampilkan error.
                        if (it.place != null && !showLoading) it.copy(isLoading = false)
                        else it.copy(isLoading = false, errorMessage = error.toUserMessage())
                    }
                }
        }
    }

    private suspend fun loadContributor(place: Place, currentUserId: String?) {
        val ownerId = place.userId ?: return
        val name = if (ownerId == currentUserId) "Kamu" else repository.getContributorName(ownerId)
        _uiState.update { it.copy(contributorName = name) }
    }

    fun deletePlace() {
        val state = _uiState.value
        val place = state.place ?: return
        if (state.isDeleting || !state.isOwner) return
        _uiState.update { it.copy(isDeleting = true, deleteError = null) }
        viewModelScope.launch {
            repository.deletePlace(place)
                .onSuccess { _uiState.update { it.copy(isDeleting = false, isDeleted = true) } }
                .onFailure { error ->
                    _uiState.update { it.copy(isDeleting = false, deleteError = error.toUserMessage()) }
                }
        }
    }

    fun clearDeleteError() {
        _uiState.update { it.copy(deleteError = null) }
    }

    private fun Throwable.toUserMessage(): String = (this as? PlaceException)?.message ?: GENERIC_ERROR

    companion object {
        private const val GENERIC_ERROR = "Terjadi kendala. Periksa koneksi internet lalu coba lagi."

        fun factory(placeId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { PlaceDetailViewModel(placeId, PlaceRepositoryProvider.repository) }
        }
    }
}
