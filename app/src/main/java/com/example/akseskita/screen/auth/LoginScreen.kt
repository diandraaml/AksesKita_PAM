package com.example.akseskita.screen.auth

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.akseskita.components.AppLogo
import com.example.akseskita.components.CustomTextField
import com.example.akseskita.components.MessageBanner
import com.example.akseskita.components.PasswordTextField
import com.example.akseskita.components.PrimaryButton
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens
import com.example.akseskita.viewmodel.AuthField
import com.example.akseskita.viewmodel.AuthFieldErrors
import com.example.akseskita.viewmodel.AuthUiState
import com.example.akseskita.viewmodel.AuthViewModel

/** Versi dengan state: menghubungkan UI dengan AuthViewModel. */
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onRegisterClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LoginContent(
        state = state,
        onLoginClick = viewModel::signIn,
        onRegisterClick = onRegisterClick,
        onFieldEdited = viewModel::clearFieldError
    )
}

/** Versi tanpa state: dipakai oleh @Preview dan mudah diuji. */
@Composable
fun LoginContent(
    state: AuthUiState,
    onLoginClick: (email: String, password: String) -> Unit,
    onRegisterClick: () -> Unit,
    onFieldEdited: (AuthField) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onLoginClick(email, password)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AkSurface)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceXl),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLg)
    ) {
        Spacer(Modifier.height(Dimens.SpaceLg))
        AppLogo(size = 56.dp)
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
            Text(
                text = "Selamat datang kembali!",
                style = MaterialTheme.typography.headlineLarge,
                color = AkTextPrimary,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = "Masuk untuk menemukan tempat yang ramah akses dan terhubung dengan komunitas inklusif.",
                style = MaterialTheme.typography.bodyLarge,
                color = AkTextSecondary
            )
        }
        if (state.isMockMode) MockModeNotice()

        Spacer(Modifier.height(Dimens.SpaceXs))
        CustomTextField(
            value = email,
            onValueChange = {
                email = it
                onFieldEdited(AuthField.Email)
            },
            label = "Email",
            placeholder = "nama@email.com",
            leadingIcon = Icons.Outlined.Email,
            errorMessage = state.fieldErrors.email,
            enabled = !state.isLoading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
        )
        PasswordTextField(
            value = password,
            onValueChange = {
                password = it
                onFieldEdited(AuthField.Password)
            },
            label = "Kata sandi",
            errorMessage = state.fieldErrors.password,
            keyboardActions = KeyboardActions(onDone = { submit() })
        )

        Column(
            modifier = Modifier.animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLg)
        ) {
            state.errorMessage?.let { MessageBanner(message = it) }
            PrimaryButton(text = "Masuk", onClick = { submit() }, isLoading = state.isLoading)
        }

        TextButton(
            onClick = onRegisterClick,
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.MinTouchTarget)
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = AkTextSecondary)) { append("Belum punya akun? ") }
                    withStyle(SpanStyle(color = AkPrimary, fontWeight = FontWeight.Bold)) { append("Daftar sekarang") }
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}


@Preview(showBackground = true, heightDp = 800)
@Composable
private fun LoginPreviewDefault() {
    AksesKitaTheme {
        LoginContent(AuthUiState(), onLoginClick = { _, _ -> }, onRegisterClick = {}, onFieldEdited = {})
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun LoginPreviewErrorAndMock() {
    AksesKitaTheme {
        LoginContent(
            AuthUiState(
                isMockMode = true,
                errorMessage = "Email atau kata sandi salah. Periksa lagi lalu coba masuk kembali.",
                fieldErrors = AuthFieldErrors(email = "Format email belum benar. Contoh: nama@email.com")
            ),
            onLoginClick = { _, _ -> }, onRegisterClick = {}, onFieldEdited = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun LoginPreviewLoading() {
    AksesKitaTheme {
        LoginContent(AuthUiState(isLoading = true), onLoginClick = { _, _ -> }, onRegisterClick = {}, onFieldEdited = {})
    }
}
