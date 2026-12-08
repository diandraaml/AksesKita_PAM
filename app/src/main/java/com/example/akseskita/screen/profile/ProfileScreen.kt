package com.example.akseskita.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.akseskita.components.MessageBanner
import com.example.akseskita.model.AuthUser
import com.example.akseskita.ui.theme.AkBackground
import com.example.akseskita.ui.theme.AkBorder
import com.example.akseskita.ui.theme.AkError
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkPrimaryDark
import com.example.akseskita.ui.theme.AkSecondary
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens
import com.example.akseskita.viewmodel.AuthViewModel

/** Versi dengan state: data profil berasal dari pengguna yang sedang login. */
@Composable
fun ProfileScreen(viewModel: AuthViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileContent(
        user = state.user,
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        onLogoutConfirmed = viewModel::signOut
    )
}

/** Versi tanpa state: dipakai oleh @Preview. */
@Composable
fun ProfileContent(
    user: AuthUser?,
    isLoading: Boolean,
    errorMessage: String?,
    onLogoutConfirmed: () -> Unit
) {
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AkBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceLg)
    ) {
        Text(
            text = "Profil",
            style = MaterialTheme.typography.headlineMedium,
            color = AkTextPrimary,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(Dimens.SpaceXl))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(AkSecondary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user?.initials ?: "?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AkPrimaryDark
                )
            }
            Spacer(Modifier.height(Dimens.SpaceLg))
            Text(
                text = user?.displayName ?: "Pengguna",
                style = MaterialTheme.typography.titleLarge,
                color = AkTextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = user?.email.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = AkTextSecondary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(Dimens.SpaceXxl))
        Text(
            text = "Informasi akun",
            style = MaterialTheme.typography.titleMedium,
            color = AkTextPrimary,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(Dimens.SpaceSm))
        AccountInfoRow(Icons.Outlined.Person, "Nama lengkap", user?.displayName ?: "-")
        HorizontalDivider(color = AkBorder)
        AccountInfoRow(Icons.Outlined.Email, "Email", user?.email ?: "-")
        HorizontalDivider(color = AkBorder)

        Spacer(Modifier.height(Dimens.SpaceXxl))
        if (errorMessage != null) {
            MessageBanner(message = errorMessage)
            Spacer(Modifier.height(Dimens.SpaceLg))
        }
        OutlinedButton(
            onClick = { showLogoutDialog = true },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.ButtonHeight),
            shape = RoundedCornerShape(Dimens.ControlRadius),
            border = BorderStroke(1.dp, if (isLoading) AkBorder else AkError),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = AkError,
                disabledContentColor = AkTextSecondary
            )
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(Dimens.SpaceSm))
            Text(
                text = if (isLoading) "Memproses…" else "Keluar",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = AkSurface,
            titleContentColor = AkTextPrimary,
            textContentColor = AkTextSecondary,
            title = { Text("Keluar dari akun?") },
            text = { Text("Kamu perlu masuk lagi untuk menggunakan AksesKita.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogoutConfirmed()
                }) {
                    Text("Keluar", color = AkError, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = AkPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun AccountInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(vertical = Dimens.SpaceMd),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = AkPrimary, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(Dimens.SpaceLg))
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = AkTextSecondary)
            Text(value, style = MaterialTheme.typography.bodyLarge, color = AkTextPrimary)
        }
    }
}

@Preview(showBackground = true, heightDp = 700)
@Composable
private fun ProfilePreview() {
    AksesKitaTheme {
        ProfileContent(
            user = AuthUser(id = "1", email = "nadia@email.com", name = "Nadia Putri"),
            isLoading = false,
            errorMessage = null,
            onLogoutConfirmed = {}
        )
    }
}
