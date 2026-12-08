
package com.example.akseskita.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.akseskita.ui.theme.AkError
import com.example.akseskita.ui.theme.AkErrorContainer
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkSecondary
import com.example.akseskita.ui.theme.AkSuccess
import com.example.akseskita.ui.theme.AkSuccessContainer
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens

enum class BannerType {
    Error, Info, Success
}

@Composable
fun MessageBanner(
    message: String,
    modifier: Modifier = Modifier,
    type: BannerType = BannerType.Error
) {
    val icon = when (type) {
        BannerType.Error -> Icons.Outlined.ErrorOutline
        BannerType.Info -> Icons.Outlined.Info
        BannerType.Success -> Icons.Outlined.CheckCircle
    }

    val iconTint = when (type) {
        BannerType.Error -> AkError
        BannerType.Info -> AkPrimary
        BannerType.Success -> AkSuccess
    }

    val background = when (type) {
        BannerType.Error -> AkErrorContainer
        BannerType.Info -> AkSecondary
        BannerType.Success -> AkSuccessContainer
    }

    val prefix = when (type) {
        BannerType.Error -> "Kesalahan: "
        BannerType.Info -> "Informasi: "
        BannerType.Success -> "Berhasil: "
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.ControlRadius))
            .background(background)
            .padding(
                horizontal = Dimens.SpaceLg,
                vertical = Dimens.SpaceMd
            )
            .semantics(mergeDescendants = true) {
                contentDescription = prefix + message
                liveRegion = if (type == BannerType.Error) {
                    LiveRegionMode.Assertive
                } else {
                    LiveRegionMode.Polite
                }
            },
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(Dimens.SpaceMd))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = AkTextPrimary
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MessageBannerPreview() {
    AksesKitaTheme {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(Dimens.ScreenPadding),
            verticalArrangement =
                androidx.compose.foundation.layout.Arrangement.spacedBy(
                    Dimens.SpaceMd
                )
        ) {
            MessageBanner(
                "Email atau kata sandi salah.",
                type = BannerType.Error
            )

            MessageBanner(
                "Mode uji: autentikasi tiruan.",
                type = BannerType.Info
            )

            MessageBanner(
                "Akun berhasil dibuat.",
                type = BannerType.Success
            )
        }
    }
}
