package com.example.akseskita.data

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.example.akseskita.model.PlaceImageUpload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import kotlin.coroutines.cancellation.CancellationException

/**
 * Membaca foto yang dipilih lewat Android Photo Picker (content:// Uri) dan memvalidasi
 * tipe serta ukurannya sebelum di-upload. Tidak berhubungan dengan Supabase.
 */
class LocalImageReader(private val resolver: ContentResolver) {

    sealed interface Result {
        data class Valid(val image: PlaceImageUpload) : Result
        data class Invalid(val message: String) : Result
    }

    /** Validasi cepat (tipe + ukuran dari metadata) tepat setelah foto dipilih. */
    suspend fun inspect(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            if (extensionFor(resolver.getType(uri)) == null) return@withContext INVALID_TYPE
            val size = querySize(uri)
            when {
                size == null -> null // ukuran diperiksa ulang saat dibaca
                size <= 0L -> UNREADABLE
                size > MAX_IMAGE_BYTES -> TOO_LARGE
                else -> null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UNREADABLE
        }
    }

    /** Membaca isi foto (maksimal [MAX_IMAGE_BYTES]) untuk di-upload. */
    suspend fun read(uri: Uri): Result = withContext(Dispatchers.IO) {
        try {
            val mimeType = resolver.getType(uri)?.lowercase()
            val extension = extensionFor(mimeType) ?: return@withContext Result.Invalid(INVALID_TYPE)
            val bytes = resolver.openInputStream(uri)?.use { readLimited(it) }
                ?: return@withContext Result.Invalid(UNREADABLE)
            when {
                bytes.isEmpty() -> Result.Invalid(UNREADABLE)
                bytes.size > MAX_IMAGE_BYTES -> Result.Invalid(TOO_LARGE)
                else -> Result.Valid(
                    PlaceImageUpload(
                        bytes = bytes,
                        mimeType = if (mimeType == "image/jpg") "image/jpeg" else mimeType!!,
                        extension = extension
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Invalid(UNREADABLE)
        }
    }

    private fun querySize(uri: Uri): Long? =
        resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (index >= 0 && cursor.moveToFirst() && !cursor.isNull(index)) cursor.getLong(index) else null
        }

    /** Membaca paling banyak MAX + 1 byte agar foto yang terlalu besar tidak dimuat seluruhnya. */
    private fun readLimited(input: InputStream): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            total += read
            output.write(buffer, 0, read)
            if (total > MAX_IMAGE_BYTES) break
        }
        return output.toByteArray()
    }

    companion object {
        /** Sama dengan file_size_limit bucket place-images (PLACE_STORAGE_SETUP.sql). */
        const val MAX_IMAGE_BYTES: Long = 5L * 1024 * 1024

        private const val INVALID_TYPE = "Format foto tidak didukung. Gunakan JPG, PNG, atau WEBP."
        private const val TOO_LARGE = "Ukuran foto melebihi 5 MB. Pilih foto yang lebih kecil."
        private const val UNREADABLE = "Foto tidak dapat dibaca. Coba pilih foto lain."

        private fun extensionFor(mimeType: String?): String? = when (mimeType?.lowercase()) {
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> null
        }
    }
}
