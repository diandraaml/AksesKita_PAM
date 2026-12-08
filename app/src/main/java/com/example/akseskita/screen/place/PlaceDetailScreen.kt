package com.example.akseskita.screen.place

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.akseskita.components.PlaceholderScreen
import com.example.akseskita.components.PrimaryButton
import com.example.akseskita.components.SecondaryButton
import com.example.akseskita.ui.theme.AksesKitaTheme

/** PLACEHOLDER. Dikerjakan Anggota 1; preview ulasan dihubungkan oleh Anggota 2. */
@Composable
fun PlaceDetailScreen(
    placeId: String,
    onBack: () -> Unit,
    onSeeAllReviews: () -> Unit,
    onWriteReview: () -> Unit
) {
    PlaceholderScreen(
        title = "Detail Tempat",
        description = "Placeholder. ID tempat yang diterima: $placeId",
        onBack = onBack
    ) {
        PrimaryButton(text = "Tulis ulasan", onClick = onWriteReview)
        SecondaryButton(text = "Lihat semua ulasan", onClick = onSeeAllReviews)
    }
}

@Preview(showBackground = true)
@Composable
private fun PlaceDetailScreenPreview() {
    AksesKitaTheme {
        PlaceDetailScreen(placeId = "contoh-tempat", onBack = {}, onSeeAllReviews = {}, onWriteReview = {})
    }
}
