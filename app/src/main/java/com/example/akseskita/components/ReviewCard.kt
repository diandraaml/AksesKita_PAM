package com.example.akseskita.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.akseskita.ui.theme.AkBorder
import com.example.akseskita.ui.theme.AkPrimaryDark
import com.example.akseskita.ui.theme.AkPrimaryLight
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AkWarning
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens

/**
 * Kartu ulasan. Parameter berupa tipe sederhana agar mudah dipakai:
 * nama pengguna dan teks tanggal disiapkan oleh ViewModel (tahap Ulasan).
 */
@Composable
fun ReviewCard(
    reviewerName: String,
    rating: Int,
    comment: String,
    dateText: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CardRadius),
        color = AkSurface,
        border = BorderStroke(1.dp, AkBorder)
    ) {
        Column(
            modifier = Modifier.padding(Dimens.SpaceLg),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AkPrimaryLight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = reviewerName.trim().firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.titleMedium,
                        color = AkPrimaryDark
                    )
                }
                Spacer(Modifier.width(Dimens.SpaceMd))
                Column {
                    Text(
                        text = reviewerName,
                        style = MaterialTheme.typography.labelLarge,
                        color = AkTextPrimary
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodySmall,
                        color = AkTextSecondary
                    )
                }
            }
            RatingStars(rating = rating)
            if (comment.isNotBlank()) {
                Text(
                    text = comment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AkTextPrimary
                )
            }
        }
    }
}

/** Bintang rating 1–5 (tampilan saja). Bintang interaktif dibuat di AddReviewScreen oleh Anggota 2. */
@Composable
fun RatingStars(rating: Int, modifier: Modifier = Modifier, starSize: Dp = 16.dp) {
    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Rating aksesibilitas $rating dari 5"
        }
    ) {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = null,
                tint = AkWarning,
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FC)
@Composable
private fun ReviewCardPreview() {
    AksesKitaTheme {
        ReviewCard(
            reviewerName = "Contoh Pengguna",
            rating = 4,
            comment = "Jalur masuk cukup lebar, tetapi toilet berada di lantai dua.",
            dateText = "6 Des 2026",
            modifier = Modifier.padding(Dimens.ScreenPadding)
        )
    }
}
