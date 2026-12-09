package com.example.akseskita.repository

import com.example.akseskita.data.SupabaseProvider
import com.example.akseskita.model.AuthUser
import com.example.akseskita.repository.mock.MockAuthRepository

/** Error autentikasi dengan pesan yang sudah siap ditampilkan kepada pengguna (bahasa Indonesia). */
class AuthException(message: String, cause: Throwable? = null) : Exception(message, cause)

sealed interface SignUpResult {
    data class SignedIn(val user: AuthUser) : SignUpResult
    data class EmailConfirmationRequired(val email: String) : SignUpResult
}

/**
 * Kontrak autentikasi. ViewModel hanya bergantung pada interface ini.
 * - [SupabaseAuthRepository]: autentikasi sungguhan (dipakai bila SUPABASE_URL dan SUPABASE_KEY terisi).
 * - [MockAuthRepository]: tiruan untuk menjalankan UI tanpa kunci Supabase (muncul banner "Mode uji").
 */
interface AuthRepository {
    /** true bila ini autentikasi tiruan; UI menampilkan penanda "Mode uji". */
    val isMock: Boolean

    /** Pengguna dari session yang tersimpan, atau null bila belum login. */
    suspend fun getCurrentUser(): AuthUser?

    suspend fun signIn(email: String, password: String): Result<AuthUser>

    suspend fun signUp(name: String, email: String, password: String): Result<SignUpResult>

    suspend fun signOut(): Result<Unit>
}

/** Satu-satunya tempat memilih implementasi repository. */
object AuthRepositoryProvider {
    fun create(): AuthRepository =
        if (SupabaseProvider.isConfigured) SupabaseAuthRepository() else MockAuthRepository()
}
