package com.example.akseskita.viewmodel

import com.example.akseskita.model.AuthUser

enum class AuthStatus { Checking, Authenticated, Unauthenticated }

enum class AuthField { Name, Email, Password, ConfirmPassword }

data class AuthFieldErrors(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmPassword: String? = null
) {
    val hasError: Boolean
        get() = name != null || email != null || password != null || confirmPassword != null

    fun clear(field: AuthField): AuthFieldErrors = when (field) {
        AuthField.Name -> copy(name = null)
        AuthField.Email -> copy(email = null)
        AuthField.Password -> copy(password = null)
        AuthField.ConfirmPassword -> copy(confirmPassword = null)
    }
}

data class AuthUiState(
    val status: AuthStatus = AuthStatus.Checking,
    val user: AuthUser? = null,
    val isLoading: Boolean = false,
    /** Kesalahan umum, misalnya email atau kata sandi salah. */
    val errorMessage: String? = null,
    /** Kesalahan per kolom hasil validasi input. */
    val fieldErrors: AuthFieldErrors = AuthFieldErrors(),
    /** Terisi (dengan alamat email) bila pendaftaran berhasil tetapi email harus dikonfirmasi dulu. */
    val pendingEmailConfirmation: String? = null,
    /** true bila memakai autentikasi tiruan (Tahap A). */
    val isMockMode: Boolean = false,
    val registrationSuccess: Boolean = false
)
