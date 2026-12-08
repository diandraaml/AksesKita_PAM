package com.example.akseskita.screen.community

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.akseskita.components.PlaceholderScreen
import com.example.akseskita.components.PrimaryButton
import com.example.akseskita.components.SecondaryButton
import com.example.akseskita.ui.theme.AksesKitaTheme

/**
 * PLACEHOLDER. Dikerjakan Anggota 3 (Komunitas) pada Tahap 6.
 * Tab "Komunitas Saya" dan "Jelajahi" dibuat sebagai composable di dalam file ini
 * (tidak perlu halaman navigasi tambahan).
 */
@Composable
fun CommunityListScreen(
    onCommunityClick: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onAddCommunityClick: () -> Unit
) {
    PlaceholderScreen(
        title = "Komunitas",
        description = "Placeholder. Daftar komunitas, tab, dan grup chat dikerjakan Anggota 3."
    ) {
        PrimaryButton(text = "Buka detail komunitas (contoh)", onClick = { onCommunityClick("contoh-komunitas") })
        SecondaryButton(text = "Buka chat (contoh)", onClick = { onOpenChat("contoh-komunitas") })
        SecondaryButton(text = "Buat komunitas", onClick = onAddCommunityClick)
    }
}

@Preview(showBackground = true)
@Composable
private fun CommunityListScreenPreview() {
    AksesKitaTheme {
        CommunityListScreen(onCommunityClick = {}, onOpenChat = {}, onAddCommunityClick = {})
    }
}
