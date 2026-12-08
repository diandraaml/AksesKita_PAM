package com.example.akseskita.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.akseskita.model.Community
import com.example.akseskita.ui.theme.AkBorder
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkPrimaryLight
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens

/**
 * Kartu komunitas bergaya aplikasi pesan (bukan feed).
 * - Belum bergabung: tombol "Gabung".
 * - Sudah bergabung: ikon panah untuk membuka grup chat.
 */
@Composable
fun CommunityCard(
    community: Community,
    memberCount: Int,
    isMember: Boolean,
    onClick: () -> Unit,
    onJoinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CardRadius),
        color = AkSurface,
        border = BorderStroke(1.dp, AkBorder)
    ) {
        Row(
            modifier = Modifier.padding(Dimens.SpaceLg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CommunityAvatar(imageUrl = community.imageUrl, name = community.name)
            Spacer(Modifier.width(Dimens.SpaceMd))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = community.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = AkTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!community.description.isNullOrBlank()) {
                    Text(
                        text = community.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AkTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "$memberCount anggota",
                    style = MaterialTheme.typography.labelMedium,
                    color = AkTextSecondary,
                    modifier = Modifier.padding(top = Dimens.SpaceXs)
                )
            }
            Spacer(Modifier.width(Dimens.SpaceSm))
            if (isMember) {
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "Buka chat ${community.name}",
                    tint = AkPrimary
                )
            } else {
                SecondaryButton(text = "Gabung", onClick = onJoinClick, modifier = Modifier)
            }
        }
    }
}

@Composable
fun CommunityAvatar(imageUrl: String?, name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(AkPrimaryLight),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNullOrBlank()) {
            Icon(
                imageVector = Icons.Outlined.Groups,
                contentDescription = null,
                tint = AkPrimary,
                modifier = Modifier.size(24.dp)
            )
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Foto komunitas $name",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(48.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F9FC)
@Composable
private fun CommunityCardPreview() {
    AksesKitaTheme {
        Column(
            modifier = Modifier.padding(Dimens.ScreenPadding),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Dimens.SpaceMd)
        ) {
            CommunityCard(PreviewData.community, memberCount = 128, isMember = false, onClick = {}, onJoinClick = {})
            CommunityCard(PreviewData.community, memberCount = 128, isMember = true, onClick = {}, onJoinClick = {})
        }
    }
}
