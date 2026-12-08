package com.example.akseskita.screen.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.akseskita.components.AppLogo
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens
import com.example.akseskita.viewmodel.AuthStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val MIN_SPLASH_MS = 1_200L

/**
 * Menampilkan splash minimal 1,2 detik, lalu menunggu pengecekan session selesai.
 * [onResolved] dipanggil sekali status session diketahui (true = sudah login).
 */
@Composable
fun SplashScreen(
    status: AuthStatus,
    onResolved: (isAuthenticated: Boolean) -> Unit
) {
    val currentOnResolved by rememberUpdatedState(onResolved)
    var minimumTimeElapsed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(MIN_SPLASH_MS)
        minimumTimeElapsed = true
    }
    LaunchedEffect(status, minimumTimeElapsed) {
        if (minimumTimeElapsed && status != AuthStatus.Checking) {
            currentOnResolved(status == AuthStatus.Authenticated)
        }
    }

    val fade = remember { Animatable(0f) }
    val grow = remember { Animatable(0.88f) }
    LaunchedEffect(Unit) {
        launch { fade.animateTo(1f, tween(500)) }
        launch { grow.animateTo(1f, tween(500, easing = FastOutSlowInEasing)) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AkSurface)
            .graphicsLayer {
                alpha = fade.value
                scaleX = grow.value
                scaleY = grow.value
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AppLogo(size = 96.dp)
        Text(
            text = "AksesKita",
            style = MaterialTheme.typography.headlineLarge,
            color = AkPrimary,
            modifier = Modifier.padding(top = Dimens.SpaceXl)
        )
        Text(
            text = "Ruang untuk Semua.",
            style = MaterialTheme.typography.bodyLarge,
            color = AkTextSecondary,
            modifier = Modifier.padding(top = Dimens.SpaceXs)
        )
        CircularProgressIndicator(
            color = AkPrimary,
            strokeWidth = 2.5.dp,
            modifier = Modifier
                .padding(top = Dimens.SpaceXxl + Dimens.SpaceLg)
                .size(28.dp)
                .semantics { contentDescription = "Memeriksa sesi masuk" }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenPreview() {
    AksesKitaTheme { SplashScreen(status = AuthStatus.Checking, onResolved = {}) }
}
