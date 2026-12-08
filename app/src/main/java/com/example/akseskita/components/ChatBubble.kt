package com.example.akseskita.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkSurfaceMuted
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens

/**
 * Bubble pesan grup (teks saja). Pesan sendiri: kanan, biru, teks putih.
 * Pesan orang lain: kiri, abu-abu muda, teks gelap, dengan nama pengirim.
 */
@Composable
fun ChatBubble(
    message: String,
    senderName: String,
    timeText: String,
    isMine: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        if (!isMine) {
            Text(
                text = senderName,
                style = MaterialTheme.typography.labelMedium,
                color = AkTextSecondary,
                modifier = Modifier.padding(start = Dimens.SpaceXs, bottom = Dimens.SpaceXs)
            )
        }
        Surface(
            color = if (isMine) AkPrimary else AkSurfaceMuted,
            shape = if (isMine) {
                RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
            } else {
                RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp)
            },
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isMine) Color.White else AkTextPrimary,
                modifier = Modifier.padding(horizontal = Dimens.SpaceLg, vertical = Dimens.SpaceMd)
            )
        }
        Text(
            text = timeText,
            style = MaterialTheme.typography.bodySmall,
            color = AkTextSecondary,
            modifier = Modifier.padding(top = Dimens.SpaceXs, start = Dimens.SpaceXs, end = Dimens.SpaceXs)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun ChatBubblePreview() {
    AksesKitaTheme {
        Column(
            modifier = Modifier.padding(Dimens.ScreenPadding),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Dimens.SpaceMd)
        ) {
            ChatBubble("Halo, ada yang tahu kafe dengan ramp di Malang?", "Contoh Pengguna", "09.15", isMine = false)
            ChatBubble("Coba cek halaman Jelajahi ya.", "Saya", "09.17", isMine = true)
        }
    }
}
