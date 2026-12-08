package com.example.akseskita.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Accessible
import androidx.compose.material.icons.outlined.Elevator
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Texture
import androidx.compose.material.icons.outlined.Wc
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.akseskita.model.FacilityStatus
import com.example.akseskita.model.FacilityType
import com.example.akseskita.model.Place
import com.example.akseskita.model.PlaceCategory
import com.example.akseskita.model.facilities
import com.example.akseskita.ui.theme.AkBorder
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkPrimaryDark
import com.example.akseskita.ui.theme.AkPrimaryLight
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkSurfaceMuted
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AkWarning
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens
import java.util.Locale

@Composable
fun PlaceCard(
    place: Place,
    averageRating: Double?,
    reviewCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CardRadius),
        color = AkSurface,
        border = BorderStroke(1.dp, AkBorder)
    ) {
        Column {
            PlaceImage(
                imageUrl = place.imageUrl,
                name = place.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
            Column(
                modifier = Modifier.padding(Dimens.SpaceLg),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
            ) {
                Text(
                    text = PlaceCategory.labelOf(place.category),
                    style = MaterialTheme.typography.labelMedium,
                    color = AkPrimary
                )
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = AkTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Place,
                        contentDescription = null,
                        tint = AkTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(Dimens.SpaceXs))
                    Text(
                        text = place.address,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AkTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                RatingSummary(averageRating = averageRating, reviewCount = reviewCount)
                FacilityChips(place = place)
            }
        }
    }
}

/** Foto tempat; menampilkan placeholder bila belum ada gambar. */
@Composable
fun PlaceImage(imageUrl: String?, name: String, modifier: Modifier = Modifier) {
    if (imageUrl.isNullOrBlank()) {
        Box(
            modifier = modifier.background(AkSurfaceMuted),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = null,
                tint = AkTextSecondary,
                modifier = Modifier.size(32.dp)
            )
        }
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = "Foto $name",
            contentScale = ContentScale.Crop,
            modifier = modifier.background(AkSurfaceMuted)
        )
    }
}

@Composable
private fun RatingSummary(averageRating: Double?, reviewCount: Int) {
    if (averageRating == null || reviewCount == 0) {
        Text(
            text = "Belum ada ulasan aksesibilitas",
            style = MaterialTheme.typography.bodySmall,
            color = AkTextSecondary
        )
        return
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription =
                "Rating aksesibilitas ${formatRating(averageRating)} dari 5, $reviewCount ulasan"
        }
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = AkWarning,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(Dimens.SpaceXs))
        Text(
            text = formatRating(averageRating),
            style = MaterialTheme.typography.labelLarge,
            color = AkTextPrimary
        )
        Spacer(Modifier.width(Dimens.SpaceXs))
        Text(
            text = "($reviewCount ulasan)",
            style = MaterialTheme.typography.bodySmall,
            color = AkTextSecondary
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FacilityChips(place: Place) {
    val available = place.facilities().filter { it.status == FacilityStatus.AVAILABLE }
    if (available.isEmpty()) {
        Text(
            text = "Belum ada fasilitas yang tercatat tersedia",
            style = MaterialTheme.typography.bodySmall,
            color = AkTextSecondary
        )
        return
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
    ) {
        available.take(3).forEach { FacilityChip(it.type) }
        if (available.size > 3) {
            Text(
                text = "+${available.size - 3} lainnya",
                style = MaterialTheme.typography.labelMedium,
                color = AkTextSecondary
            )
        }
    }
}

@Composable
private fun FacilityChip(type: FacilityType) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AkPrimaryLight)
            .padding(horizontal = Dimens.SpaceSm, vertical = Dimens.SpaceXs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = type.icon(),
            contentDescription = null,
            tint = AkPrimaryDark,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(Dimens.SpaceXs))
        Text(
            text = type.shortLabel,
            style = MaterialTheme.typography.labelMedium,
            color = AkPrimaryDark
        )
    }
}

/** Ikon outline untuk setiap jenis fasilitas (dipakai juga oleh halaman detail tempat). */
fun FacilityType.icon() = when (this) {
    FacilityType.WHEELCHAIR_RAMP -> Icons.Outlined.Accessible
    FacilityType.ACCESSIBLE_LIFT -> Icons.Outlined.Elevator
    FacilityType.ACCESSIBLE_TOILET -> Icons.Outlined.Wc
    FacilityType.WIDE_ENTRANCE -> Icons.Outlined.MeetingRoom
    FacilityType.GUIDING_BLOCK -> Icons.Outlined.Texture
    FacilityType.PRIORITY_PARKING -> Icons.Outlined.LocalParking
}

internal fun formatRating(value: Double): String =
    String.format(Locale.forLanguageTag("id-ID"), "%.1f", value)

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FC)
@Composable
private fun PlaceCardPreview() {
    AksesKitaTheme {
        Column(
            modifier = Modifier.padding(Dimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLg)
        ) {
            PlaceCard(PreviewData.place, averageRating = 4.5, reviewCount = 12, onClick = {})
            PlaceCard(
                PreviewData.place.copy(wheelchairRamp = null, accessibleToilet = null, wideEntrance = null),
                averageRating = null,
                reviewCount = 0,
                onClick = {}
            )
        }
    }
}
