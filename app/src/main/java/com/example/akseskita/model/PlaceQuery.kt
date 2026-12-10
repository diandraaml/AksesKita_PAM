package com.example.akseskita.model

enum class PlaceSortOption(val label: String) {
    NEWEST("Terbaru"),
    OLDEST("Terlama"),
    NAME_ASC("Nama A–Z")
}

/** Kriteria daftar tempat. Semua kriteria digabung (AND) dan dijalankan di database. */
data class PlaceQuery(
    val search: String = "",
    val category: PlaceCategory? = null,
    val facilities: Set<FacilityType> = emptySet(),
    val sort: PlaceSortOption = PlaceSortOption.NEWEST
)

/** Satu halaman hasil dari database. [totalCount] = jumlah seluruh baris yang cocok (null bila tidak tersedia). */
data class PlacePage(
    val items: List<Place>,
    val totalCount: Long?,
    val offset: Int
)
