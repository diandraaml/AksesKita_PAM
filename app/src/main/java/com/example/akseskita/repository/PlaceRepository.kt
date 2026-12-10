package com.example.akseskita.repository

import com.example.akseskita.model.Place
import com.example.akseskita.model.PlaceImageUpload
import com.example.akseskita.model.PlaceInput
import com.example.akseskita.model.PlacePage
import com.example.akseskita.model.PlaceQuery
import kotlinx.coroutines.flow.SharedFlow

/** Error Direktori Tempat dengan pesan yang siap ditampilkan kepada pengguna (bahasa Indonesia). */
class PlaceException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** Peristiwa perubahan data; ViewModel daftar/detail memakainya untuk memuat ulang data terbaru. */
sealed interface PlaceChange {
    val placeId: String

    data class Saved(override val placeId: String) : PlaceChange
    data class Deleted(override val placeId: String) : PlaceChange
}

/**
 * Kontrak akses data Direktori Tempat (tabel places + bucket place-images).
 * ViewModel hanya bergantung pada interface ini; Composable tidak memanggil Supabase langsung.
 */
interface PlaceRepository {
    val changes: SharedFlow<PlaceChange>

    /** ID akun yang sedang login (dari session Supabase Auth), atau null. */
    fun currentUserId(): String?

    /** Satu halaman tempat; pencarian, filter, sorting, dan pagination dijalankan di database. */
    suspend fun getPlaces(query: PlaceQuery, offset: Int, limit: Int): Result<PlacePage>

    /** null bila tempat tidak ditemukan. */
    suspend fun getPlaceById(placeId: String): Result<Place?>

    /** Nama kontributor dari tabel profiles; null bila tidak dapat dibaca (tidak dianggap error). */
    suspend fun getContributorName(userId: String): String?

    suspend fun addPlace(input: PlaceInput, image: PlaceImageUpload): Result<Place>

    /** [newImage] null = foto lama dipertahankan. */
    suspend fun updatePlace(original: Place, input: PlaceInput, newImage: PlaceImageUpload?): Result<Place>

    suspend fun deletePlace(place: Place): Result<Unit>
}

/** Satu instance bersama agar event [PlaceRepository.changes] sampai ke semua ViewModel tempat. */
object PlaceRepositoryProvider {
    val repository: PlaceRepository by lazy { SupabasePlaceRepository() }
}
