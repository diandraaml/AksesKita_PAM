package com.example.akseskita.screen.review

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.viewmodel.ReviewViewModel

@Composable
fun AddReviewScreen(
    placeId: String,
    onBack: () -> Unit,
    reviewViewModel: ReviewViewModel = viewModel()
) {
    val uiState by reviewViewModel.uiState.collectAsState()
    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            reviewViewModel.clearMessages()
            onBack()
        }
    }

    var rating by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "‹ Kembali",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.clickable { onBack() }
        )

        Text(
            text = "Tulis Ulasan",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Bagikan pengalamanmu mengenai aksesibilitas tempat ini.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Berikan Rating",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (star in 1..5) {
                Text(
                    text = if (star <= rating) "★" else "☆",
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (star <= rating)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.outline,
                    modifier = Modifier.clickable {
                        rating = star
                    }
                )

                Spacer(modifier = Modifier.width(8.dp))
            }
        }

        Text(
            text = when (rating) {
                1 -> "Sangat buruk"
                2 -> "Kurang baik"
                3 -> "Cukup"
                4 -> "Baik"
                5 -> "Sangat baik"
                else -> "Pilih rating 1 sampai 5"
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Komentar",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            placeholder = {
                Text("Ceritakan kondisi aksesibilitas tempat ini...")
            },
            shape = RoundedCornerShape(12.dp),
            enabled = !uiState.isSubmitting
        )

        Text(
            text = "Contoh: Apakah tersedia jalur kursi roda, toilet aksesibel, atau petunjuk untuk tunanetra?",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        uiState.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                reviewViewModel.addReview(
                    placeId = placeId,
                    rating = rating,
                    comment = comment
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = rating in 1..5 &&
                    comment.isNotBlank() &&
                    !uiState.isSubmitting
        ) {
            if (uiState.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.height(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Kirim Ulasan")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddReviewScreenPreview() {
    AksesKitaTheme {
        Surface {
            AddReviewScreen(
                placeId = "contoh-tempat",
                onBack = {}
            )
        }
    }
}