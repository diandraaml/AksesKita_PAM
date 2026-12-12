package com.example.akseskita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.akseskita.model.Review
import com.example.akseskita.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewUiState(
    val reviews: List<Review> = emptyList(),
    val reviewerNames: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class ReviewViewModel(
    private val repository: ReviewRepository = ReviewRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    // Mengambil daftar ulasan berdasarkan tempat
    fun loadReviews(placeId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                val reviews = repository.getReviews(placeId)

                val names = repository.getReviewerNames(
                    reviews.map { it.userId }.distinct()
                )

                _uiState.update {
                    it.copy(
                        reviews = reviews,
                        reviewerNames = names,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Gagal mengambil ulasan."
                    )
                }
            }
        }
    }

    // Menambahkan ulasan baru
    fun addReview(
        placeId: String,
        rating: Int,
        comment: String
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    error = null,
                    successMessage = null
                )
            }

            try {
                repository.addReview(placeId, rating, comment)

                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        successMessage = "Ulasan berhasil dikirim."
                    )
                }

                loadReviews(placeId)

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        error = e.message ?: "Gagal mengirim ulasan."
                    )
                }
            }
        }
    }

    // Mengedit ulasan
    fun updateReview(
        reviewId: String,
        rating: Int,
        comment: String,
        placeId: String
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    error = null,
                    successMessage = null
                )
            }

            try {
                repository.updateReview(reviewId, rating, comment)

                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        successMessage = "Ulasan berhasil diperbarui."
                    )
                }

                loadReviews(placeId)

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        error = e.message ?: "Gagal memperbarui ulasan."
                    )
                }
            }
        }
    }

    // Menghapus ulasan
    fun deleteReview(
        reviewId: String,
        placeId: String
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    error = null,
                    successMessage = null
                )
            }

            try {
                repository.deleteReview(reviewId)

                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        successMessage = "Ulasan berhasil dihapus."
                    )
                }

                loadReviews(placeId)

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        error = e.message ?: "Gagal menghapus ulasan."
                    )
                }
            }
        }
    }

    // Membersihkan pesan notifikasi
    fun clearMessages() {
        _uiState.update {
            it.copy(
                error = null,
                successMessage = null
            )
        }
    }
    fun isOwnReview(review: Review): Boolean {
        return try {
            repository.currentUserId() == review.userId
        } catch (_: Exception) {
            false
        }
    }
}
