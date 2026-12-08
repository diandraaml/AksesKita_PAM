package com.example.akseskita.viewmodel

/** Validasi input autentikasi (logika murni, mudah diuji). */
object AuthValidator {
    // Di Tahap B, atur "minimum password length" di dashboard Supabase agar sama dengan nilai ini.
    const val MIN_PASSWORD_LENGTH = 8

    private val EMAIL_REGEX =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

    fun validateName(name: String): String? {
        val value = name.trim()
        return when {
            value.isEmpty() -> "Nama lengkap wajib diisi."
            value.length < 2 -> "Nama lengkap minimal 2 karakter."
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val value = email.trim()
        return when {
            value.isEmpty() -> "Email wajib diisi."
            !EMAIL_REGEX.matches(value) -> "Format email belum benar. Contoh: nama@email.com"
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? =
        if (password.isEmpty()) "Kata sandi wajib diisi." else null

    fun validateNewPassword(password: String): String? = when {
        password.isEmpty() -> "Kata sandi wajib diisi."
        password.length < MIN_PASSWORD_LENGTH -> "Kata sandi minimal $MIN_PASSWORD_LENGTH karakter."
        !password.any { it.isLetter() } || !password.any { it.isDigit() } ->
            "Gunakan kombinasi huruf dan angka."
        else -> null
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? = when {
        confirmPassword.isEmpty() -> "Konfirmasi kata sandi wajib diisi."
        confirmPassword != password -> "Konfirmasi kata sandi tidak sama."
        else -> null
    }

    fun validateLogin(email: String, password: String) = AuthFieldErrors(
        email = validateEmail(email),
        password = validateLoginPassword(password)
    )

    fun validateRegister(name: String, email: String, password: String, confirmPassword: String) =
        AuthFieldErrors(
            name = validateName(name),
            email = validateEmail(email),
            password = validateNewPassword(password),
            confirmPassword = validateConfirmPassword(password, confirmPassword)
        )
}
