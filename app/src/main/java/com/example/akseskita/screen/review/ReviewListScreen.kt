package com.example.akseskita.screen.review

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.akseskita.components.PlaceholderScreen
import com.example.akseskita.components.PrimaryButton
import com.example.akseskita.ui.theme.AksesKitaTheme

/** PLACEHOLDER. Dikerjakan Anggota 2 (Ulasan Aksesibilitas) pada Tahap 5. */
@Composable
fun ReviewListScreen(
    placeId: String,
    onBack: () -> Unit,
    onWriteReview: () -> Unit
) {
    PlaceholderScreen(
        title = "Ulasan",
        description = "Placeholder. ID tempat: $placeId",
        onBack = onBack
    ) {
        PrimaryButton(text = "Tulis ulasan", onClick = onWriteReview)
    }
}

@Preview(showBackground = true)
@Composable
private fun ReviewListScreenPreview() {
    AksesKitaTheme { ReviewListScreen(placeId = "contoh-tempat", onBack = {}, onWriteReview = {}) }
}
