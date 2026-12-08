package com.example.akseskita.screen.community

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.akseskita.components.PlaceholderScreen
import com.example.akseskita.ui.theme.AksesKitaTheme

/** PLACEHOLDER. Dikerjakan Anggota 3 (pembuat komunitas otomatis menjadi anggota). */
@Composable
fun AddCommunityScreen(onBack: () -> Unit) {
    PlaceholderScreen(
        title = "Buat Komunitas",
        description = "Placeholder. Form komunitas dikerjakan Anggota 3.",
        onBack = onBack
    )
}

@Preview(showBackground = true)
@Composable
private fun AddCommunityScreenPreview() {
    AksesKitaTheme { AddCommunityScreen(onBack = {}) }
}
