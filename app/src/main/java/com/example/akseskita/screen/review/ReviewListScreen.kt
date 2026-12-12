package com.example.akseskita.screen.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.akseskita.model.Review
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.viewmodel.ReviewViewModel

@Composable
fun ReviewListScreen(
    placeId: String,
    onBack: () -> Unit,
    onWriteReview: () -> Unit,
    reviewViewModel: ReviewViewModel = viewModel()
) {
    val uiState by reviewViewModel.uiState.collectAsState()

    var selectedReview by remember { mutableStateOf<Review?>(null) }
    var editingRating by remember { mutableIntStateOf(0) }
    var editingComment by remember { mutableStateOf("") }
    var deletingReview by remember { mutableStateOf<Review?>(null) }

    val isPreview = LocalInspectionMode.current

    LaunchedEffect(placeId) {
        if (!isPreview) {
            reviewViewModel.loadReviews(placeId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("‹ Kembali")
        }

        Text(
            text = "Ulasan Aksesibilitas",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Pengalaman pengguna mengenai aksesibilitas tempat ini.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Button(
            onClick = onWriteReview,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Text(" + Tulis Ulasan")
        }

        uiState.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        uiState.successMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            uiState.reviews.isEmpty() -> {
                Text(
                    text = "Belum ada ulasan untuk tempat ini. Jadilah yang pertama memberikan ulasan!",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = uiState.reviews,
                        key = { it.id }
                    ) { review ->

                        ReviewItem(
                            review = review,
                            reviewerName = uiState.reviewerNames[review.userId]
                                ?: "Anggota AksesKita",
                            isOwnReview = reviewViewModel.isOwnReview(review),
                            onEdit = {
                                selectedReview = review
                                editingRating = review.rating
                                editingComment = review.comment.orEmpty()
                            },
                            onDelete = {
                                deletingReview = review
                            }
                        )
                    }
                }
            }
        }
    }

    // Dialog edit ulasan
    selectedReview?.let { review ->
        AlertDialog(
            onDismissRequest = {
                selectedReview = null
            },
            title = {
                Text("Edit Ulasan")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Rating")

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        (1..5).forEach { star ->
                            TextButton(
                                onClick = {
                                    editingRating = star
                                }
                            ) {
                                Text(
                                    text = if (star <= editingRating) "★" else "☆",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editingComment,
                        onValueChange = {
                            editingComment = it
                        },
                        label = {
                            Text("Komentar")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = editingRating in 1..5 &&
                            editingComment.isNotBlank() &&
                            !uiState.isSubmitting,
                    onClick = {
                        reviewViewModel.updateReview(
                            reviewId = review.id,
                            rating = editingRating,
                            comment = editingComment,
                            placeId = placeId
                        )
                        selectedReview = null
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedReview = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog konfirmasi hapus
    deletingReview?.let { review ->
        AlertDialog(
            onDismissRequest = {
                deletingReview = null
            },
            title = {
                Text("Hapus Ulasan?")
            },
            text = {
                Text("Apakah kamu yakin ingin menghapus ulasan ini?")
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        reviewViewModel.deleteReview(
                            reviewId = review.id,
                            placeId = placeId
                        )
                        deletingReview = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deletingReview = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ReviewItem(
    review: Review,
    reviewerName: String,
    isOwnReview: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = reviewerName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "★".repeat(review.rating) +
                        "☆".repeat(5 - review.rating),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = review.comment.orEmpty(),
                style = MaterialTheme.typography.bodyMedium
            )

            if (isOwnReview) {
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(onClick = onEdit) {
                        Text("Edit")
                    }

                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))

                    TextButton(onClick = onDelete) {
                        Text(
                            text = "Hapus",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ReviewListScreenPreview() {
    AksesKitaTheme {
        ReviewListScreen(
            placeId = "contoh-tempat",
            onBack = {},
            onWriteReview = {}
        )
    }
}