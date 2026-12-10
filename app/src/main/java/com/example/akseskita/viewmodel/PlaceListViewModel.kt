package com.example.akseskita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.akseskita.model.FacilityType
import com.example.akseskita.model.PlaceCategory
import com.example.akseskita.model.PlacePage
import com.example.akseskita.model.PlaceSortOption
import com.example.akseskita.repository.PlaceException
import com.example.akseskita.repository.PlaceRepository
import com.example.akseskita.repository.PlaceRepositoryProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State halaman Jelajahi. Pencarian, filter, sorting, dan pagination dijalankan di database
 * (offset + limit), lalu halaman baru digabung tanpa duplikasi.
 *
 * Setiap perubahan kriteria menaikkan [requestVersion]; hasil request lama yang datang terlambat
 * diabaikan sehingga data dari kriteria berbeda tidak tercampur.
 */
class PlaceListViewModel(private val repository: PlaceRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaceListUiState())
    val uiState: StateFlow<PlaceListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var searchJob: Job? = null
    private var requestVersion = 0

    private enum class LoadMode { Initial, Refresh, Silent }

    init {
        loadFirstPage(LoadMode.Initial)
        // Tempat baru / diubah / dihapus di halaman lain -> muat ulang tanpa mengosongkan daftar.
        viewModelScope.launch {
            repository.changes.collect { loadFirstPage(LoadMode.Silent) }
        }
    }

    // ------------------------------------------------------------------ aksi pengguna

    fun onSearchTextChange(text: String) {
        val value = text.take(MAX_SEARCH_LENGTH)
        if (value == _uiState.value.searchText) return
        _uiState.update { it.copy(searchText = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadFirstPage(LoadMode.Initial)
        }
    }

    /** Tombol cari pada keyboard: jalankan segera tanpa menunggu debounce. */
    fun onSearchSubmit() {
        searchJob?.cancel()
        loadFirstPage(LoadMode.Initial)
    }

    fun clearSearch() {
        if (_uiState.value.searchText.isEmpty()) return
        searchJob?.cancel()
        _uiState.update { it.copy(searchText = "") }
        loadFirstPage(LoadMode.Initial)
    }

    fun onCategorySelected(category: PlaceCategory?) {
        if (category == _uiState.value.selectedCategory) return
        _uiState.update { it.copy(selectedCategory = category) }
        loadFirstPage(LoadMode.Initial)
    }

    fun onFacilitiesApplied(facilities: Set<FacilityType>) {
        if (facilities == _uiState.value.selectedFacilities) return
        _uiState.update { it.copy(selectedFacilities = facilities) }
        loadFirstPage(LoadMode.Initial)
    }

    fun onSortSelected(sort: PlaceSortOption) {
        if (sort == _uiState.value.sort) return
        _uiState.update { it.copy(sort = sort) }
        loadFirstPage(LoadMode.Initial)
    }

    fun clearAllCriteria() {
        searchJob?.cancel()
        _uiState.update {
            it.copy(searchText = "", selectedCategory = null, selectedFacilities = emptySet())
        }
        loadFirstPage(LoadMode.Initial)
    }

    fun refresh() = loadFirstPage(LoadMode.Refresh)

    fun retry() = loadFirstPage(LoadMode.Initial)

    fun onTransientMessageShown() {
        _uiState.update { it.copy(transientMessage = null) }
    }

    /** Dipanggil UI saat daftar mendekati item terakhir. Aman dipanggil berulang kali. */
    fun loadNextPage() {
        val state = _uiState.value
        if (state.isInitialLoading || state.isRefreshing || state.isLoadingMore) return
        if (state.endReached || state.errorMessage != null || state.loadMoreError != null) return
        if (loadJob?.isActive == true) return

        val version = requestVersion
        val query = state.toQuery()
        val offset = state.places.size
        _uiState.update { it.copy(isLoadingMore = true, loadMoreError = null) }

        loadJob = viewModelScope.launch {
            repository.getPlaces(query, offset = offset, limit = PAGE_SIZE)
                .onSuccess { page ->
                    if (version != requestVersion) return@onSuccess
                    _uiState.update { current ->
                        val merged = (current.places + page.items).distinctBy { it.id }
                        current.copy(
                            places = merged,
                            totalCount = page.totalCount ?: current.totalCount,
                            isLoadingMore = false,
                            endReached = isLastPage(page, merged.size)
                        )
                    }
                }
                .onFailure { error ->
                    if (version != requestVersion) return@onFailure
                    _uiState.update { it.copy(isLoadingMore = false, loadMoreError = error.toUserMessage()) }
                }
        }
    }

    /** Tombol "Coba lagi" di bawah daftar. */
    fun retryLoadMore() {
        _uiState.update { it.copy(loadMoreError = null) }
        loadNextPage()
    }

    // ------------------------------------------------------------------ internal

    private fun loadFirstPage(mode: LoadMode) {
        loadJob?.cancel()
        val version = ++requestVersion
        val query = _uiState.value.toQuery()

        _uiState.update {
            it.copy(
                isInitialLoading = mode == LoadMode.Initial,
                isRefreshing = mode == LoadMode.Refresh,
                isLoadingMore = false,
                endReached = false,
                errorMessage = null,
                loadMoreError = null,
                // Refresh / silent mempertahankan data lama sampai data baru tiba.
                places = if (mode == LoadMode.Initial) emptyList() else it.places,
                totalCount = if (mode == LoadMode.Initial) null else it.totalCount
            )
        }

        loadJob = viewModelScope.launch {
            repository.getPlaces(query, offset = 0, limit = PAGE_SIZE)
                .onSuccess { page ->
                    if (version != requestVersion) return@onSuccess
                    val items = page.items.distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            places = items,
                            totalCount = page.totalCount,
                            isInitialLoading = false,
                            isRefreshing = false,
                            endReached = isLastPage(page, items.size)
                        )
                    }
                }
                .onFailure { error ->
                    if (version != requestVersion) return@onFailure
                    val message = error.toUserMessage()
                    _uiState.update {
                        val hasData = it.places.isNotEmpty()
                        it.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            errorMessage = if (hasData) null else message,
                            transientMessage = if (hasData) message else null,
                            // Data lama tetap tampil, tetapi jangan lanjut paginasi dari data usang.
                            endReached = hasData
                        )
                    }
                }
        }
    }

    private fun isLastPage(page: PlacePage, loadedCount: Int): Boolean =
        page.totalCount?.let { loadedCount >= it } ?: (page.items.size < PAGE_SIZE)

    private fun Throwable.toUserMessage(): String = (this as? PlaceException)?.message ?: GENERIC_ERROR

    companion object {
        const val PAGE_SIZE = 10
        private const val SEARCH_DEBOUNCE_MS = 400L
        private const val MAX_SEARCH_LENGTH = 100
        private const val GENERIC_ERROR = "Terjadi kendala. Periksa koneksi internet lalu coba lagi."

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { PlaceListViewModel(PlaceRepositoryProvider.repository) }
        }
    }
}
