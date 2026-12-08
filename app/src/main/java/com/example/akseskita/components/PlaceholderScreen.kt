package com.example.akseskita.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.akseskita.ui.theme.AkBackground
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens

/**
 * KERANGKA SEMENTARA untuk screen yang belum dikerjakan.
 * Pemilik fitur cukup mengganti isi screen-nya dan tidak lagi memakai komponen ini.
 */
@Composable
fun PlaceholderScreen(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AkBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceLg),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali")
            }
        }
        Text(title, style = MaterialTheme.typography.headlineMedium, color = AkTextPrimary)
        Text(description, style = MaterialTheme.typography.bodyMedium, color = AkTextSecondary)
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun PlaceholderScreenPreview() {
    AksesKitaTheme {
        PlaceholderScreen(title = "Judul Halaman", description = "Deskripsi placeholder.", onBack = {})
    }
}
