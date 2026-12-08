package com.example.akseskita.model

/** Identitas pengguna yang sedang login (dari session autentikasi). */
data class AuthUser(
    val id: String,
    val email: String,
    val name: String
) {
    val displayName: String
        get() = name.ifBlank { email.substringBefore('@') }

    val firstName: String
        get() = displayName.trim().substringBefore(' ')

    val initials: String
        get() = displayName.trim()
            .split(' ')
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "?" }
}
