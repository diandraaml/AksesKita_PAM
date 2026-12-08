package com.example.akseskita.screen.place

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.akseskita.components.PlaceholderScreen
import com.example.akseskita.ui.theme.AksesKitaTheme

/** PLACEHOLDER. Dikerjakan Anggota 1 (form tambah tempat + upload foto ke Supabase Storage). */
@Composable
fun AddPlaceScreen(onBack: () -> Unit) {
    PlaceholderScreen(
        title = "Tambah Tempat",
        description = "Placeholder. Form tempat dan upload foto dikerjakan Anggota 1.",
        onBack = onBack
    )
}

@Preview(showBackground = true)
@Composable
private fun AddPlaceScreenPreview() {
    AksesKitaTheme { AddPlaceScreen(onBack = {}) }
}
