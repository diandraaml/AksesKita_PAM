package com.example.akseskita.repository.mock

import com.example.akseskita.model.AuthUser
import com.example.akseskita.repository.AuthException
import com.example.akseskita.repository.AuthRepository
import com.example.akseskita.repository.SignUpResult
import kotlinx.coroutines.delay

/**
 * AUTENTIKASI TIRUAN, hanya untuk menguji UI dan navigasi sebelum Supabase terhubung.
 * Data hanya di memori (hilang saat aplikasi dimatikan) dan BUKAN autentikasi sungguhan.
 * Dihapus pada Tahap B.
 *
 * @param requireEmailConfirmation set true untuk menguji tampilan "cek email" setelah daftar.
 */
class MockAuthRepository(
    private val requireEmailConfirmation: Boolean = false
) : AuthRepository {

    override val isMock: Boolean = true

    private data class Account(val id: String, val name: String, val email: String, val password: String)

    private val accounts = mutableMapOf(
        DEMO_EMAIL to Account("mock-user-demo", "Nadia Putri", DEMO_EMAIL, DEMO_PASSWORD)
    )
    private var currentUser: AuthUser? = null

    override suspend fun getCurrentUser(): AuthUser? = currentUser

    override suspend fun signIn(email: String, password: String): Result<AuthUser> {
        delay(NETWORK_DELAY_MS)
        val account = accounts[email.trim().lowercase()]
        if (account == null || account.password != password) {
            return Result.failure(
                AuthException("Email atau kata sandi salah. Periksa lagi lalu coba masuk kembali.")
            )
        }
        val user = account.toUser()
        currentUser = user
        return Result.success(user)
    }

    override suspend fun signUp(name: String, email: String, password: String): Result<SignUpResult> {
        delay(NETWORK_DELAY_MS)
        val key = email.trim().lowercase()
        if (accounts.containsKey(key)) {
            return Result.failure(
                AuthException("Email ini sudah terdaftar. Coba masuk atau gunakan email lain.")
            )
        }
        val account = Account("mock-user-${accounts.size + 1}", name.trim(), key, password)
        accounts[key] = account
        if (requireEmailConfirmation) {
            return Result.success(SignUpResult.EmailConfirmationRequired(key))
        }
        val user = account.toUser()
        currentUser = user
        return Result.success(SignUpResult.SignedIn(user))
    }

    override suspend fun signOut(): Result<Unit> {
        delay(300)
        currentUser = null
        return Result.success(Unit)
    }

    private fun Account.toUser() = AuthUser(id = id, email = email, name = name)

    companion object {
        const val DEMO_EMAIL = "demo@akseskita.test"
        const val DEMO_PASSWORD = "Demo1234"
        private const val NETWORK_DELAY_MS = 800L
    }
}
