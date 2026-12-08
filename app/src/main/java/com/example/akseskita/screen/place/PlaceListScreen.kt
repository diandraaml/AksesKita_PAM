package com.example.akseskita.screen.place

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.akseskita.components.PlaceholderScreen
import com.example.akseskita.components.PrimaryButton
import com.example.akseskita.components.SecondaryButton
import com.example.akseskita.ui.theme.AksesKitaTheme

/** PLACEHOLDER. Dikerjakan Anggota 1 (Direktori Tempat) pada Tahap 4. */
@Composable
fun PlaceListScreen(
    onPlaceClick: (String) -> Unit,
    onAddPlaceClick: () -> Unit
) {
    PlaceholderScreen(
        title = "Jelajahi",
        description = "Placeholder. Daftar tempat, pencarian, dan filter dikerjakan Anggota 1."
    ) {
        PrimaryButton(text = "Buka detail tempat (contoh)", onClick = { onPlaceClick("contoh-tempat") })
        SecondaryButton(text = "Tambah tempat", onClick = onAddPlaceClick)
    }
}

@Preview(showBackground = true)
@Composable
private fun PlaceListScreenPreview() {
    AksesKitaTheme { PlaceListScreen(onPlaceClick = {}, onAddPlaceClick = {}) }
}
