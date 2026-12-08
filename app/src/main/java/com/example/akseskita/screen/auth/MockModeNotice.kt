package com.example.akseskita.screen.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.akseskita.components.BannerType
import com.example.akseskita.components.MessageBanner
import com.example.akseskita.repository.mock.MockAuthRepository

/** Penanda agar autentikasi tiruan tidak disangka autentikasi sungguhan. Dihapus pada Tahap B. */
@Composable
internal fun MockModeNotice(modifier: Modifier = Modifier) {
    MessageBanner(
        message = "Mode uji: autentikasi tiruan, belum terhubung ke Supabase. " +
            "Akun uji: ${MockAuthRepository.DEMO_EMAIL} / ${MockAuthRepository.DEMO_PASSWORD}",
        type = BannerType.Info,
        modifier = modifier
    )
}
