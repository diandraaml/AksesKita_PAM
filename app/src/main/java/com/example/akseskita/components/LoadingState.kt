package com.example.akseskita.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens

@Composable
fun LoadingState(
    modifier: Modifier = Modifier,
    message: String = "Memuat data…"
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = AkPrimary)
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = AkTextSecondary,
            modifier = Modifier.padding(top = Dimens.SpaceLg)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingStatePreview() {
    AksesKitaTheme { LoadingState() }
}
