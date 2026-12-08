package com.example.akseskita.screen.community

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.akseskita.components.PlaceholderScreen
import com.example.akseskita.components.PrimaryButton
import com.example.akseskita.ui.theme.AksesKitaTheme

/** PLACEHOLDER. Dikerjakan Anggota 3. */
@Composable
fun CommunityDetailScreen(
    communityId: String,
    onBack: () -> Unit,
    onOpenChat: () -> Unit
) {
    PlaceholderScreen(
        title = "Detail Komunitas",
        description = "Placeholder. ID komunitas: $communityId",
        onBack = onBack
    ) {
        PrimaryButton(text = "Buka chat", onClick = onOpenChat)
    }
}

@Preview(showBackground = true)
@Composable
private fun CommunityDetailScreenPreview() {
    AksesKitaTheme {
        CommunityDetailScreen(communityId = "contoh-komunitas", onBack = {}, onOpenChat = {})
    }
}
