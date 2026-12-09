package com.example.akseskita.repository

import android.util.Log
import com.example.akseskita.data.SupabaseProvider
import com.example.akseskita.model.AuthUser
import com.example.akseskita.model.Profile
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.exception.AuthWeakPasswordException
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Autentikasi sungguhan memakai Supabase Auth (email + kata sandi).
 * - Metadata registrasi: key "name" (dibaca trigger database untuk mengisi profiles.name).
 * - Nama tampilan dibaca dari tabel profiles; bila gagal, memakai metadata atau bagian depan email.
 * - Session disimpan dan dipulihkan otomatis oleh Supabase Auth SDK.
 */
class SupabaseAuthRepository : AuthRepository {

    override val isMock: Boolean = false

    private val auth: Auth
        get() = SupabaseProvider.client.auth

    override suspend fun getCurrentUser(): AuthUser? {
        try {
            val status = withTimeoutOrNull(SESSION_CHECK_TIMEOUT_MS) {
                auth.sessionStatus.first { it !is SessionStatus.Initializing }
            }
            val session = (status as? SessionStatus.Authenticated)?.session ?: return null
            val userInfo = session.user ?: auth.retrieveUserForCurrentSession()
            return userInfo.toAuthUser()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Gagal memeriksa session: ${e::class.simpleName}")
            return null
        }
    }

    override suspend fun signIn(email: String, password: String): Result<AuthUser> =
        safeAuthCall {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            val userInfo = auth.currentUserOrNull() ?: throw AuthException(GENERIC_ERROR)
            userInfo.toAuthUser()
        }

    override suspend fun signUp(name: String, email: String, password: String): Result<SignUpResult> =
        safeAuthCall {
            val created = auth.signUpWith(Email) {
                this.email = email
                this.password = password
                data = buildJsonObject { put("name", name) } // dibaca trigger -> profiles.name
            }
            val session = auth.currentSessionOrNull()
            if (session != null) {
                // Konfirmasi email nonaktif: pengguna langsung login.
                val userInfo = session.user ?: created ?: throw AuthException(GENERIC_ERROR)
                SignUpResult.SignedIn(userInfo.toAuthUser(fallbackName = name))
            } else {
                // Dengan konfirmasi email aktif, Supabase tidak mengembalikan error untuk email yang
                // sudah terdaftar; ciri-cirinya: daftar identitas kosong.
                if (created?.identities?.isEmpty() == true) {
                    throw AuthException(EMAIL_TAKEN)
                }
                SignUpResult.EmailConfirmationRequired(email)
            }
        }

    override suspend fun signOut(): Result<Unit> {
        try {
            try {
                auth.signOut()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Gagal menghubungi server (mis. offline): tetap keluar dari perangkat ini.
                auth.clearSession()
            }
            return Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.failure(e.toAuthException())
        }
    }

    // ---------------------------------------------------------------- helper

    private suspend fun <T> safeAuthCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: AuthException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e.toAuthException())
        }

    private suspend fun UserInfo.toAuthUser(fallbackName: String? = null): AuthUser {
        val profileName = fetchProfileName(id)
        val metadataName = userMetadata?.get("name")?.jsonPrimitive?.contentOrNull
        val name = listOf(profileName, metadataName, fallbackName)
            .firstOrNull { !it.isNullOrBlank() }
            .orEmpty()
        return AuthUser(id = id, email = email.orEmpty(), name = name)
    }

    /** Nama dari tabel profiles (sumber utama). Gagal baca tidak menggagalkan login. */
    private suspend fun fetchProfileName(userId: String): String? =
        try {
            SupabaseProvider.client.postgrest
                .from("profiles")
                .select { filter { eq("id", userId) } }
                .decodeSingleOrNull<Profile>()
                ?.name
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Tabel profiles belum bisa dibaca (${e::class.simpleName}). Periksa AUTH_SCHEMA.sql.")
            null
        }

    private fun Throwable.toAuthException(): AuthException {
        val message = when (this) {
            is AuthWeakPasswordException -> WEAK_PASSWORD
            is AuthRestException -> restErrorMessage(this)
            is IOException -> NETWORK_ERROR
            else -> if (this::class.simpleName?.contains("Timeout") == true) NETWORK_ERROR else GENERIC_ERROR
        }
        Log.w(TAG, "Auth error: ${this::class.simpleName}")
        return AuthException(message, this)
    }

    private fun restErrorMessage(e: AuthRestException): String = when (e.errorCode) {
        AuthErrorCode.InvalidCredentials ->
            "Email atau kata sandi salah. Periksa lagi lalu coba masuk kembali."
        AuthErrorCode.EmailNotConfirmed ->
            "Email belum dikonfirmasi. Buka tautan konfirmasi di email kamu, lalu coba masuk lagi."
        AuthErrorCode.UserAlreadyExists, AuthErrorCode.EmailExists -> EMAIL_TAKEN
        AuthErrorCode.WeakPassword -> WEAK_PASSWORD
        AuthErrorCode.OverEmailSendRateLimit, AuthErrorCode.OverRequestRateLimit ->
            "Terlalu banyak percobaan. Tunggu beberapa saat lalu coba lagi."
        AuthErrorCode.SignupDisabled, AuthErrorCode.EmailProviderDisabled ->
            "Pendaftaran dan masuk dengan email sedang dinonaktifkan."
        AuthErrorCode.EmailAddressInvalid -> "Alamat email tidak valid."
        AuthErrorCode.UserBanned -> "Akun ini sedang dibatasi. Hubungi pengelola AksesKita."
        else -> GENERIC_ERROR
    }

    private companion object {
        const val TAG = "AksesKitaAuth"
        const val SESSION_CHECK_TIMEOUT_MS = 15_000L
        const val GENERIC_ERROR = "Terjadi kendala. Periksa koneksi internet lalu coba lagi."
        const val NETWORK_ERROR = "Tidak dapat terhubung ke server. Periksa koneksi internet lalu coba lagi."
        const val EMAIL_TAKEN = "Email ini sudah terdaftar. Coba masuk atau gunakan email lain."
        const val WEAK_PASSWORD =
            "Kata sandi terlalu lemah. Gunakan minimal 8 karakter dengan kombinasi huruf dan angka."
    }
}
