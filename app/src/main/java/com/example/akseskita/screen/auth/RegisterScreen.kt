package com.example.akseskita.screen.auth

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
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
import com.example.akseskita.ui.theme.AkSecondary
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens
import com.example.akseskita.viewmodel.AuthField
import com.example.akseskita.viewmodel.AuthFieldErrors
import com.example.akseskita.viewmodel.AuthUiState
import com.example.akseskita.viewmodel.AuthValidator
import com.example.akseskita.viewmodel.AuthViewModel

/** Versi dengan state: menghubungkan UI dengan AuthViewModel. */
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.registrationSuccess) {
        if (state.registrationSuccess) {
            viewModel.clearMessages()
            onBackClick()
        }
    }
    RegisterContent(
        state = state,
        onRegisterClick = viewModel::signUp,
        onBackClick = onBackClick,
        onFieldEdited = viewModel::clearFieldError
    )
}

/** Versi tanpa state: dipakai oleh @Preview. */
@Composable
fun RegisterContent(
    state: AuthUiState,
    onRegisterClick: (name: String, email: String, password: String, confirmPassword: String) -> Unit,
    onBackClick: () -> Unit,
    onFieldEdited: (AuthField) -> Unit
) {
    val pendingEmail = state.pendingEmailConfirmation
    if (pendingEmail != null) {
        EmailConfirmationContent(email = pendingEmail, onContinue = onBackClick)
    } else {
        RegisterForm(
            state = state,
            onRegisterClick = onRegisterClick,
            onBackClick = onBackClick,
            onFieldEdited = onFieldEdited
        )
    }
}

@Composable
private fun RegisterForm(
    state: AuthUiState,
    onRegisterClick: (String, String, String, String) -> Unit,
    onBackClick: () -> Unit,
    onFieldEdited: (AuthField) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val moveDown = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
    val submit = {
        focusManager.clearFocus()
        onRegisterClick(name, email, password, confirmPassword)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AkSurface)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceLg),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLg)
    ) {
        IconButton(onClick = onBackClick, enabled = !state.isLoading) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Kembali ke halaman masuk",
                tint = AkTextPrimary
            )
        }
        AppLogo(size = 48.dp)
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
            Text(
                text = "Buat akun baru",
                style = MaterialTheme.typography.headlineLarge,
                color = AkTextPrimary,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = "Bergabung dengan AksesKita untuk menemukan tempat yang ramah akses dan berbagi pengalamanmu.",
                style = MaterialTheme.typography.bodyLarge,
                color = AkTextSecondary
            )
        }
        if (state.isMockMode) MockModeNotice()

        Spacer(Modifier.height(Dimens.SpaceXs))
        CustomTextField(
            value = name,
            onValueChange = {
                name = it
                onFieldEdited(AuthField.Name)
            },
            label = "Nama lengkap",
            leadingIcon = Icons.Outlined.Person,
            errorMessage = state.fieldErrors.name,
            enabled = !state.isLoading,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            keyboardActions = moveDown
        )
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
            keyboardActions = moveDown
        )
        PasswordTextField(
            value = password,
            onValueChange = {
                password = it
                onFieldEdited(AuthField.Password)
            },
            label = "Kata sandi",
            helperText = "Minimal ${AuthValidator.MIN_PASSWORD_LENGTH} karakter, kombinasi huruf dan angka.",
            errorMessage = state.fieldErrors.password,
            imeAction = ImeAction.Next,
            keyboardActions = moveDown
        )
        PasswordTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                onFieldEdited(AuthField.ConfirmPassword)
            },
            label = "Konfirmasi kata sandi",
            errorMessage = state.fieldErrors.confirmPassword,
            keyboardActions = KeyboardActions(onDone = { submit() })
        )

        Column(
            modifier = Modifier.animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLg)
        ) {
            state.errorMessage?.let { MessageBanner(message = it) }
            PrimaryButton(text = "Daftar", onClick = { submit() }, isLoading = state.isLoading)
        }

        TextButton(
            onClick = onBackClick,
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.MinTouchTarget)
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = AkTextSecondary)) { append("Sudah punya akun? ") }
                    withStyle(SpanStyle(color = AkPrimary, fontWeight = FontWeight.Bold)) { append("Masuk") }
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Ditampilkan bila Supabase meminta konfirmasi email setelah pendaftaran (Tahap B). */
@Composable
private fun EmailConfirmationContent(email: String, onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AkSurface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceXxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLg, Alignment.CenterVertically)
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(AkSecondary),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.MarkEmailRead, contentDescription = null, tint = AkPrimary, modifier = Modifier.size(40.dp))
        }
        Text(
            text = "Cek email kamu",
            style = MaterialTheme.typography.headlineMedium,
            color = AkTextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = "Kami mengirim tautan konfirmasi ke $email. Buka tautan itu, lalu masuk ke AksesKita.",
            style = MaterialTheme.typography.bodyLarge,
            color = AkTextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(Dimens.SpaceSm))
        PrimaryButton(text = "Ke halaman masuk", onClick = onContinue)
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun RegisterPreviewDefault() {
    AksesKitaTheme {
        RegisterContent(AuthUiState(isMockMode = true), onRegisterClick = { _, _, _, _ -> }, onBackClick = {}, onFieldEdited = {})
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun RegisterPreviewErrors() {
    AksesKitaTheme {
        RegisterContent(
            AuthUiState(
                errorMessage = "Email ini sudah terdaftar. Coba masuk atau gunakan email lain.",
                fieldErrors = AuthFieldErrors(
                    name = "Nama lengkap wajib diisi.",
                    confirmPassword = "Konfirmasi kata sandi tidak sama."
                )
            ),
            onRegisterClick = { _, _, _, _ -> }, onBackClick = {}, onFieldEdited = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 700)
@Composable
private fun RegisterPreviewConfirmation() {
    AksesKitaTheme {
        RegisterContent(
            AuthUiState(pendingEmailConfirmation = "nadia@email.com"),
            onRegisterClick = { _, _, _, _ -> }, onBackClick = {}, onFieldEdited = {}
        )
    }
}
