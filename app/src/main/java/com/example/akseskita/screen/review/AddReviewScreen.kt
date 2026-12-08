package com.example.akseskita.screen.review

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.akseskita.components.PlaceholderScreen
import com.example.akseskita.ui.theme.AksesKitaTheme

/** PLACEHOLDER. Dikerjakan Anggota 2 (rating bintang interaktif + input ulasan). */
@Composable
fun AddReviewScreen(
    placeId: String,
    onBack: () -> Unit
) {
    PlaceholderScreen(
        title = "Tulis Ulasan",
        description = "Placeholder. ID tempat: $placeId",
        onBack = onBack
    )
}

@Preview(showBackground = true)
@Composable
private fun AddReviewScreenPreview() {
    AksesKitaTheme { AddReviewScreen(placeId = "contoh-tempat", onBack = {}) }
}
