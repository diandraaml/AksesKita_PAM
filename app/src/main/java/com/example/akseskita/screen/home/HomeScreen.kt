package com.example.akseskita.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.akseskita.components.AppLogo
import com.example.akseskita.components.BannerType
import com.example.akseskita.components.MessageBanner
import com.example.akseskita.ui.theme.AkBackground
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens
import com.example.akseskita.viewmodel.AuthViewModel

/** Beranda SEMENTARA untuk menguji navigasi setelah login. Beranda lengkap dibuat di tahap berikutnya. */
@Composable
fun HomeScreen(viewModel: AuthViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(userFirstName = state.user?.firstName.orEmpty())
}

@Composable
fun HomeContent(userFirstName: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AkBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceLg)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppLogo(size = 40.dp)
            Spacer(Modifier.width(Dimens.SpaceMd))
            Text(
                text = "AksesKita",
                style = MaterialTheme.typography.titleLarge,
                color = AkPrimary
            )
        }
        Spacer(Modifier.height(Dimens.SpaceXxl))
        Text(
            text = if (userFirstName.isBlank()) "Halo!" else "Halo, $userFirstName!",
            style = MaterialTheme.typography.titleMedium,
            color = AkTextSecondary
        )
        Spacer(Modifier.height(Dimens.SpaceXs))
        Text(
            text = "Ruang untuk Semua",
            style = MaterialTheme.typography.headlineLarge,
            color = AkTextPrimary,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(Dimens.SpaceSm))
        Text(
            text = "Temukan tempat dengan fasilitas yang sesuai dengan kebutuhanmu.",
            style = MaterialTheme.typography.bodyLarge,
            color = AkTextSecondary
        )
        Spacer(Modifier.height(Dimens.SpaceXl))
        MessageBanner(
            message = "Beranda lengkap akan dikerjakan pada tahap berikutnya.",
            type = BannerType.Info
        )
    }
}

@Preview(showBackground = true, heightDp = 700)
@Composable
private fun HomePreview() {
    AksesKitaTheme { HomeContent(userFirstName = "Nadia") }
}
