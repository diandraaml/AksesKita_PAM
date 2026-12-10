package com.example.akseskita.repository

import android.util.Log
import com.example.akseskita.data.SupabaseProvider
import com.example.akseskita.model.Place
import com.example.akseskita.model.PlaceImageUpload
import com.example.akseskita.model.PlaceInput
import com.example.akseskita.model.PlacePage
import com.example.akseskita.model.PlaceQuery
import com.example.akseskita.model.PlaceSortOption
import com.example.akseskita.model.Profile
import com.example.akseskita.model.toInsert
import com.example.akseskita.model.toUpdate
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.PostgrestQueryBuilder
import io.github.jan.supabase.storage.BucketApi
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

/**
 * Implementasi [PlaceRepository] memakai Supabase client bersama ([SupabaseProvider]).
 *
 * - Tabel: public.places (RLS aktif, lihat PLACES_SCHEMA.sql).
 * - Storage: bucket publik "place-images", path "<user_id>/<uuid>.<ext>" (lihat PLACE_STORAGE_SETUP.sql).
 * - Kolom image_url menyimpan public URL; path storage diturunkan kembali dari URL saat perlu dihapus.
 * - user_id TIDAK dikirim saat insert: database mengisinya dengan auth.uid() dari session login.
 */
class SupabasePlaceRepository : PlaceRepository {

    private val _changes = MutableSharedFlow<PlaceChange>(extraBufferCapacity = 16)
    override val changes: SharedFlow<PlaceChange> = _changes.asSharedFlow()

    private val places: PostgrestQueryBuilder
        get() = SupabaseProvider.client.from(TABLE_PLACES)

    private val bucket: BucketApi
        get() = SupabaseProvider.client.storage.from(BUCKET_PLACE_IMAGES)

    override fun currentUserId(): String? {
        if (!SupabaseProvider.isConfigured) return null
        return try {
            SupabaseProvider.client.auth.currentUserOrNull()?.id
        } catch (e: Exception) {
            null
        }
    }

    // ------------------------------------------------------------------ READ

    override suspend fun getPlaces(query: PlaceQuery, offset: Int, limit: Int): Result<PlacePage> =
        safeCall {
            val term = sanitizeSearchTerm(query.search)
            val result = places.select(columns = Columns.ALL) {
                count(Count.EXACT)
                filter {
                    if (term.isNotEmpty()) {
                        or {
                            ilike("name", "%$term%")
                            ilike("address", "%$term%")
                        }
                    }
                    query.category?.let { eq("category", it.key) }
                    // Setiap fasilitas yang dipilih wajib tercatat TERSEDIA (true).
                    query.facilities.forEach { eq(it.column, true) }
                }
                // Kolom id sebagai pengurut kedua agar urutan stabil antar halaman (tidak ada duplikasi/lompatan).
                when (query.sort) {
                    PlaceSortOption.NEWEST -> order("created_at", Order.DESCENDING)
                    PlaceSortOption.OLDEST -> order("created_at", Order.ASCENDING)
                    PlaceSortOption.NAME_ASC -> order("name", Order.ASCENDING)
                }
                order("id", Order.ASCENDING)
                range(offset.toLong(), (offset + limit - 1).toLong())
            }
            PlacePage(
                items = result.decodeList<Place>(),
                totalCount = result.countOrNull(),
                offset = offset
            )
        }

    override suspend fun getPlaceById(placeId: String): Result<Place?> = safeCall {
        if (!isUuid(placeId)) return@safeCall null
        places.select(columns = Columns.ALL) {
            filter { eq("id", placeId) }
        }.decodeSingleOrNull<Place>()
    }

    override suspend fun getContributorName(userId: String): String? =
        try {
            SupabaseProvider.client.from(TABLE_PROFILES)
                .select(columns = Columns.list("id", "name")) { filter { eq("id", userId) } }
                .decodeSingleOrNull<Profile>()
                ?.name
                ?.takeIf { it.isNotBlank() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Policy profiles mungkin hanya mengizinkan membaca profil sendiri: bukan error fatal.
            Log.w(TAG, "Nama kontributor tidak dapat dibaca (${e::class.simpleName})")
            null
        }

    // ------------------------------------------------------------------ CREATE

    override suspend fun addPlace(input: PlaceInput, image: PlaceImageUpload): Result<Place> =
        safeCall {
            val userId = currentUserId() ?: throw PlaceException(SESSION_EXPIRED)
            val path = uploadImage(userId, image)
            try {
                val created = places.insert(input.toInsert(bucket.publicUrl(path))) {
                    select()
                }.decodeSingleOrNull<Place>() ?: throw PlaceException(GENERIC_ERROR)
                _changes.tryEmit(PlaceChange.Saved(created.id))
                created
            } catch (e: Throwable) {
                // Insert gagal: hapus foto yang sudah ter-upload agar tidak menjadi file yatim.
                removeImageQuietly(path)
                throw e
            }
        }

    // ------------------------------------------------------------------ UPDATE

    override suspend fun updatePlace(
        original: Place,
        input: PlaceInput,
        newImage: PlaceImageUpload?
    ): Result<Place> = safeCall {
        val userId = currentUserId() ?: throw PlaceException(SESSION_EXPIRED)
        // Pemeriksaan UI saja; keamanan sebenarnya dijamin policy RLS "places_update_own".
        if (original.userId != userId) throw PlaceException(NOT_OWNER)

        val newPath = newImage?.let { uploadImage(userId, it) }
        val imageUrl = newPath?.let { bucket.publicUrl(it) } ?: original.imageUrl
        try {
            val updated = places.update(input.toUpdate(imageUrl)) {
                select()
                filter { eq("id", original.id) }
            }.decodeSingleOrNull<Place>()
                // RLS menyaring baris milik orang lain -> hasil kosong, bukan error.
                ?: throw PlaceException(NOT_OWNER_OR_MISSING)

            if (newPath != null) {
                original.imageUrl?.let { storagePathFromUrl(it) }?.let { removeImageQuietly(it) }
            }
            _changes.tryEmit(PlaceChange.Saved(updated.id))
            updated
        } catch (e: Throwable) {
            newPath?.let { removeImageQuietly(it) }
            throw e
        }
    }

    // ------------------------------------------------------------------ DELETE

    override suspend fun deletePlace(place: Place): Result<Unit> = safeCall {
        currentUserId() ?: throw PlaceException(SESSION_EXPIRED)
        val deleted = places.delete {
            select()
            filter { eq("id", place.id) }
        }.decodeList<Place>()
        if (deleted.isEmpty()) throw PlaceException(NOT_OWNER_OR_MISSING)

        place.imageUrl?.let { storagePathFromUrl(it) }?.let { removeImageQuietly(it) }
        _changes.tryEmit(PlaceChange.Deleted(place.id))
        Unit
    }

    // ------------------------------------------------------------------ storage helper

    /** Upload foto ke "<userId>/<uuid>.<ext>" dan mengembalikan path-nya. */
    private suspend fun uploadImage(userId: String, image: PlaceImageUpload): String {
        val path = "$userId/${UUID.randomUUID()}.${image.extension}"
        bucket.upload(path, image.bytes) {
            upsert = false
            contentType = ContentType.parse(image.mimeType)
        }
        return path
    }

    /** Penghapusan best effort (tetap berjalan walau coroutine sedang dibatalkan). */
    private suspend fun removeImageQuietly(path: String) {
        withContext(NonCancellable) {
            try {
                bucket.delete(path)
            } catch (e: Exception) {
                Log.w(TAG, "Foto tidak dapat dihapus dari storage (${e::class.simpleName})")
            }
        }
    }

    // ------------------------------------------------------------------ helper umum

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e.toPlaceException())
        }

    private fun Throwable.toPlaceException(): PlaceException {
        if (this is PlaceException) return this
        Log.w(TAG, "Place error: ${this::class.simpleName}: ${(this as? PostgrestRestException)?.code ?: ""}")
        val message = when (this) {
            is PostgrestRestException -> postgrestMessage(this)
            is RestException -> storageMessage(this)
            is IOException -> NETWORK_ERROR
            is IllegalStateException ->
                if (!SupabaseProvider.isConfigured) NOT_CONFIGURED else GENERIC_ERROR
            else ->
                if (this::class.simpleName?.contains("Timeout") == true) NETWORK_ERROR else GENERIC_ERROR
        }
        return PlaceException(message, this)
    }

    private fun postgrestMessage(e: PostgrestRestException): String = when (e.code) {
        "42501" -> PERMISSION_DENIED
        "23503" -> HAS_RELATED_DATA
        "23514", "23502", "22001" -> INVALID_DATA
        "22P02" -> NOT_OWNER_OR_MISSING
        "PGRST204", "42703" -> SCHEMA_OUTDATED
        "PGRST205", "42P01" -> TABLE_MISSING
        "PGRST301", "PGRST303" -> SESSION_EXPIRED
        else -> if (e.statusCode == 401) SESSION_EXPIRED else GENERIC_ERROR
    }

    private fun storageMessage(e: RestException): String {
        val text = listOfNotNull(e.error, e.description, e.message).joinToString(" ").lowercase()
        return when {
            "bucket not found" in text -> BUCKET_MISSING
            "too large" in text || "maximum allowed size" in text || e.statusCode == 413 -> FILE_TOO_LARGE
            "mime type" in text || "invalid_mime_type" in text -> FILE_TYPE_INVALID
            "row-level security" in text || "unauthorized" in text || e.statusCode == 403 -> STORAGE_DENIED
            e.statusCode == 401 -> SESSION_EXPIRED
            else -> GENERIC_ERROR
        }
    }

    companion object {
        private const val TAG = "AksesKitaPlace"

        const val TABLE_PLACES = "places"
        private const val TABLE_PROFILES = "profiles"
        const val BUCKET_PLACE_IMAGES = "place-images"

        private val UUID_REGEX =
            Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

        private fun isUuid(value: String) = UUID_REGEX.matches(value)

        /**
         * Membersihkan kata kunci pencarian: wildcard (% _ *), backslash, dan tanda baca yang
         * punya arti khusus di filter PostgREST diganti spasi agar input pengguna tidak mengubah query.
         */
        internal fun sanitizeSearchTerm(raw: String): String =
            raw.replace(Regex("""[%_*\\,()":]"""), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
                .take(100)

        /** ".../object/public/place-images/<path>" -> "<path>". null bila URL bukan dari bucket ini. */
        internal fun storagePathFromUrl(url: String): String? {
            val marker = "/object/public/$BUCKET_PLACE_IMAGES/"
            val index = url.indexOf(marker)
            if (index < 0) return null
            return url.substring(index + marker.length)
                .substringBefore('?')
                .takeIf { it.isNotBlank() }
        }

        private const val GENERIC_ERROR = "Terjadi kendala. Periksa koneksi internet lalu coba lagi."
        private const val NETWORK_ERROR =
            "Tidak dapat terhubung ke server. Periksa koneksi internet lalu coba lagi."
        private const val NOT_CONFIGURED =
            "Supabase belum dikonfigurasi. Isi SUPABASE_URL dan SUPABASE_KEY di local.properties."
        private const val SESSION_EXPIRED = "Sesi kamu sudah berakhir. Silakan masuk kembali."
        private const val NOT_OWNER =
            "Hanya kontributor yang menambahkan tempat ini yang dapat mengubah atau menghapusnya."
        private const val NOT_OWNER_OR_MISSING =
            "Tempat tidak ditemukan atau kamu tidak memiliki izin untuk mengubahnya."
        private const val PERMISSION_DENIED =
            "Akses ditolak oleh database. Pastikan kamu sudah masuk dan policy tabel places sudah dipasang."
        private const val HAS_RELATED_DATA =
            "Tempat ini sudah memiliki data terkait (misalnya ulasan) sehingga belum dapat dihapus."
        private const val INVALID_DATA = "Data tempat tidak memenuhi aturan database. Periksa kembali isian form."
        private const val SCHEMA_OUTDATED =
            "Struktur tabel places belum diperbarui. Jalankan PLACES_SCHEMA.sql di Supabase SQL Editor."
        private const val TABLE_MISSING =
            "Tabel places belum tersedia. Jalankan PLACES_SCHEMA.sql di Supabase SQL Editor."
        private const val BUCKET_MISSING =
            "Bucket foto belum tersedia. Jalankan PLACE_STORAGE_SETUP.sql di Supabase SQL Editor."
        private const val STORAGE_DENIED =
            "Foto tidak dapat di-upload karena izin storage ditolak. Periksa policy bucket place-images."
        private const val FILE_TOO_LARGE = "Ukuran foto terlalu besar. Pilih foto maksimal 5 MB."
        private const val FILE_TYPE_INVALID = "Format foto tidak didukung. Gunakan JPG, PNG, atau WEBP."
    }
}
