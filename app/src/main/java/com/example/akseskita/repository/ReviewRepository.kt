package com.example.akseskita.repository

import com.example.akseskita.data.SupabaseProvider
import com.example.akseskita.model.Profile
import com.example.akseskita.model.Review
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

/**
 * Repository untuk fitur Ulasan Aksesibilitas.
 * Menggunakan SupabaseProvider yang sudah tersedia.
 */
class ReviewRepository {

    private val client
        get() = SupabaseProvider.client

    fun currentUserId(): String =
        client.auth.currentUserOrNull()?.id
            ?: error("Silakan login terlebih dahulu.")

    // Mengambil semua ulasan berdasarkan tempat
    suspend fun getReviews(placeId: String): List<Review> {
        return client.from("reviews").select {
            filter {
                eq("place_id", placeId)
            }
            order("created_at", Order.DESCENDING)
            order("id", Order.DESCENDING)
        }.decodeList<Review>()
    }

    // Mengirim ulasan baru
    suspend fun addReview(
        placeId: String,
        rating: Int,
        comment: String
    ): Review {
        require(rating in 1..5) {
            "Rating harus antara 1 sampai 5."
        }

        val text = comment.trim()
        require(text.isNotEmpty()) {
            "Komentar tidak boleh kosong."
        }

        val userId = currentUserId()

        return client.from("reviews")
            .insert(
                ReviewInsert(
                    userId = userId,
                    placeId = placeId,
                    rating = rating,
                    comment = text
                )
            ) {
                select()
            }
            .decodeSingle<Review>()
    }

    // Mengedit ulasan milik pengguna sendiri
    suspend fun updateReview(
        reviewId: String,
        rating: Int,
        comment: String
    ): Review {
        require(rating in 1..5) {
            "Rating harus antara 1 sampai 5."
        }

        val text = comment.trim()
        require(text.isNotEmpty()) {
            "Komentar tidak boleh kosong."
        }

        val userId = currentUserId()

        return client.from("reviews")
            .update(
                ReviewUpdate(
                    rating = rating,
                    comment = text
                )
            ) {
                filter {
                    eq("id", reviewId)
                    eq("user_id", userId)
                }
                select()
            }
            .decodeSingleOrNull<Review>()
            ?: error("Ulasan tidak ditemukan atau bukan milikmu.")
    }

    // Menghapus ulasan milik pengguna sendiri
    suspend fun deleteReview(reviewId: String) {
        val userId = currentUserId()

        val deleted = client.from("reviews").delete {
            filter {
                eq("id", reviewId)
                eq("user_id", userId)
            }
            select()
        }.decodeList<Review>()

        check(deleted.isNotEmpty()) {
            "Ulasan tidak ditemukan atau bukan milikmu."
        }
    }

    // Mengambil nama kontributor dari tabel profiles
    suspend fun getReviewerNames(
        userIds: List<String>
    ): Map<String, String> {
        if (userIds.isEmpty()) return emptyMap()

        return client.from("profiles")
            .select(columns = Columns.list("id", "name")) {
                filter {
                    isIn("id", userIds.distinct())
                }
            }
            .decodeList<Profile>()
            .associate {
                it.id to (it.name?.takeIf(String::isNotBlank)
                    ?: "Anggota AksesKita")
            }
    }
}

@Serializable
private data class ReviewInsert(
    @SerialName("user_id") val userId: String,
    @SerialName("place_id") val placeId: String,
    val rating: Int,
    val comment: String
)

@Serializable
private data class ReviewUpdate(
    val rating: Int,
    val comment: String
)