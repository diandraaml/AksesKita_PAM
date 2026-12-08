package com.example.akseskita.screen.community

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.akseskita.components.PlaceholderScreen
import com.example.akseskita.ui.theme.AksesKitaTheme

/** PLACEHOLDER. Dikerjakan Anggota 3 (grup chat teks, Supabase Realtime jika memungkinkan). */
@Composable
fun ChatScreen(
    communityId: String,
    onBack: () -> Unit
) {
    PlaceholderScreen(
        title = "Chat Komunitas",
        description = "Placeholder. ID komunitas: $communityId",
        onBack = onBack
    )
}

@Preview(showBackground = true)
@Composable
private fun ChatScreenPreview() {
    AksesKitaTheme { ChatScreen(communityId = "contoh-komunitas", onBack = {}) }
}
