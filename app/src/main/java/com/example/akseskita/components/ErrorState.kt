package com.example.akseskita.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.akseskita.ui.theme.AkError
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens

@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    title: String = "Terjadi kendala",
    onRetry: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = AkError,
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = AkTextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Dimens.SpaceLg)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = AkTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Dimens.SpaceSm)
        )
        if (onRetry != null) {
            SecondaryButton(
                text = "Coba lagi",
                onClick = onRetry,
                modifier = Modifier.padding(top = Dimens.SpaceXl)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStatePreview() {
    AksesKitaTheme {
        ErrorState(message = "Data tidak dapat dimuat. Periksa koneksi internet lalu coba lagi.", onRetry = {})
    }
}
