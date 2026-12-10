package com.example.akseskita.viewmodel

import com.example.akseskita.model.FacilityType
import com.example.akseskita.model.Place
import com.example.akseskita.model.PlaceCategory
import com.example.akseskita.model.PlaceQuery
import com.example.akseskita.model.PlaceSortOption

data class PlaceListUiState(
    // Kriteria
    val searchText: String = "",
    val selectedCategory: PlaceCategory? = null,
    val selectedFacilities: Set<FacilityType> = emptySet(),
    val sort: PlaceSortOption = PlaceSortOption.NEWEST,

    // Data
    val places: List<Place> = emptyList(),
    /** Jumlah seluruh hasil yang cocok (dari header Content-Range PostgREST). */
    val totalCount: Long? = null,

    // Status
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val endReached: Boolean = false,
    /** Error saat halaman pertama gagal dan belum ada data untuk ditampilkan. */
    val errorMessage: String? = null,
    /** Error saat memuat halaman berikutnya (ditampilkan di bawah daftar dengan tombol coba lagi). */
    val loadMoreError: String? = null,
    /** Pesan sekali tampil (snackbar), misalnya refresh gagal padahal data lama masih ada. */
    val transientMessage: String? = null
) {
    val activeFilterCount: Int
        get() = (if (selectedCategory != null) 1 else 0) + selectedFacilities.size

    val hasActiveCriteria: Boolean
        get() = searchText.isNotBlank() || activeFilterCount > 0

    fun toQuery(): PlaceQuery = PlaceQuery(
        search = searchText.trim(),
        category = selectedCategory,
        facilities = selectedFacilities,
        sort = sort
    )
}
