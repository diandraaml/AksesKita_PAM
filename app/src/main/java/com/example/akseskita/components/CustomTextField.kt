package com.example.akseskita.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.akseskita.ui.theme.AkBorderStrong
import com.example.akseskita.ui.theme.AkError
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkTextPrimary
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme
import com.example.akseskita.ui.theme.Dimens

/**
 * Text field standar AksesKita. Label selalu terlihat; pesan error berupa teks (tidak hanya warna).
 * [helperText] tampil di bawah kolom selama tidak ada error.
 */
@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    helperText: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    errorMessage: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    val supporting = errorMessage ?: helperText
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        enabled = enabled,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null) } },
        trailingIcon = trailingIcon,
        isError = errorMessage != null,
        supportingText = supporting?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else minLines,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(Dimens.ControlRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = AkTextPrimary,
            unfocusedTextColor = AkTextPrimary,
            focusedContainerColor = AkSurface,
            unfocusedContainerColor = AkSurface,
            errorContainerColor = AkSurface,
            focusedBorderColor = AkPrimary,
            unfocusedBorderColor = AkBorderStrong,
            errorBorderColor = AkError,
            focusedLabelColor = AkPrimary,
            unfocusedLabelColor = AkTextSecondary,
            errorLabelColor = AkError,
            cursorColor = AkPrimary,
            focusedLeadingIconColor = AkPrimary,
            unfocusedLeadingIconColor = AkTextSecondary,
            errorLeadingIconColor = AkError,
            focusedSupportingTextColor = AkTextSecondary,
            unfocusedSupportingTextColor = AkTextSecondary
        )
    )
}

@Composable
fun PasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    helperText: String? = null,
    leadingIcon: ImageVector? = Icons.Outlined.Lock,
    errorMessage: String? = null,
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    CustomTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        helperText = helperText,
        leadingIcon = leadingIcon,
        errorMessage = errorMessage,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = keyboardActions,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (visible) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun TextFieldPreview() {
    AksesKitaTheme {
        Column(modifier = Modifier.padding(Dimens.ScreenPadding)) {
            CustomTextField(value = "nadia@email.com", onValueChange = {}, label = "Email", leadingIcon = Icons.Outlined.Email)
            PasswordTextField(value = "rahasia1", onValueChange = {}, label = "Kata sandi", helperText = "Minimal 8 karakter.")
            CustomTextField(value = "", onValueChange = {}, label = "Nama lengkap", errorMessage = "Nama lengkap wajib diisi.")
        }
    }
}
