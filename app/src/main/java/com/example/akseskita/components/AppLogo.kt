package com.example.akseskita.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AksesKitaTheme

/**
 * Logo AksesKita (digambar dengan Canvas, selalu tajam di semua ukuran).
 * Konsep: cincin terbuka = ruang yang terbuka untuk semua; sosok manusia dengan tangan terbuka
 * di dalamnya = sambutan, kebebasan bergerak, dan keterhubungan. Bukan simbol satu jenis disabilitas.
 *
 * @param withBackground true: kotak membulat biru dengan simbol putih; false: simbol biru saja.
 * @param contentDescription null = dekoratif (dipakai bila nama aplikasi sudah tertulis di dekatnya).
 */
@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    withBackground: Boolean = true,
    contentDescription: String? = null
) {
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier.clearAndSetSemantics { }
    }
    Canvas(modifier = modifier.size(size).then(semanticsModifier)) {
        val u = this.size.minDimension / 100f
        val markColor = if (withBackground) AkSurface else AkPrimary
        val strokeWidth = 6.5f * u

        if (withBackground) {
            drawRoundRect(color = AkPrimary, cornerRadius = CornerRadius(28f * u, 28f * u))
        }
        // Cincin terbuka (celah di sisi kanan)
        drawArc(
            color = markColor,
            startAngle = 30f,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = Offset(17f * u, 19f * u),
            size = Size(66f * u, 66f * u),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        // Kepala
        drawCircle(color = markColor, radius = 6.5f * u, center = Offset(50f * u, 41f * u))
        // Badan dan tangan terbuka
        fun stroke(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(
            color = markColor,
            start = Offset(x1 * u, y1 * u),
            end = Offset(x2 * u, y2 * u),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        stroke(50f, 54f, 50f, 70f)
        stroke(50f, 56f, 36f, 48f)
        stroke(50f, 56f, 64f, 48f)
    }
}

@Preview(showBackground = true)
@Composable
private fun AppLogoPreview() {
    AksesKitaTheme {
        androidx.compose.foundation.layout.Row {
            AppLogo(size = 96.dp)
            AppLogo(size = 96.dp, withBackground = false)
            AppLogo(size = 32.dp)
        }
    }
}
