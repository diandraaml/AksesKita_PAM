package com.example.akseskita.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AksesKitaColorScheme = lightColorScheme(
    primary = AkPrimary,
    onPrimary = Color.White,
    primaryContainer = AkPrimaryLight,
    onPrimaryContainer = AkPrimaryDark,
    secondary = AkPrimaryDark,
    onSecondary = Color.White,
    background = AkBackground,
    onBackground = AkTextPrimary,
    surface = AkSurface,
    onSurface = AkTextPrimary,
    surfaceVariant = AkSurfaceMuted,
    onSurfaceVariant = AkTextSecondary,
    outline = AkBorder,
    outlineVariant = AkBorder,
    error = AkError,
    onError = Color.White
)

private val AksesKitaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

/** Ukuran dan jarak standar (kelipatan 4dp / 8dp). */
object Dimens {
    val ScreenPadding = 20.dp
    val SpaceXs = 4.dp
    val SpaceSm = 8.dp
    val SpaceMd = 12.dp
    val SpaceLg = 16.dp
    val SpaceXl = 24.dp
    val SpaceXxl = 32.dp

    val CardRadius = 16.dp
    val ControlRadius = 12.dp

    val MinTouchTarget = 48.dp
    val ButtonHeight = 52.dp
}

// Sengaja TANPA dynamic color agar identitas warna #006BE3 tetap konsisten.
@Composable
fun AksesKitaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AksesKitaColorScheme,
        typography = AppTypography,
        shapes = AksesKitaShapes,
        content = content
    )
}
