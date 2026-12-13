package com.example.akseskita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.akseskita.repository.AuthException
import com.example.akseskita.repository.AuthRepository
import com.example.akseskita.repository.AuthRepositoryProvider
import com.example.akseskita.repository.SignUpResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/**
 * Satu AuthViewModel untuk seluruh aplikasi (dibuat di AppNavigation, terikat ke Activity).
 * Screen -> AuthViewModel -> AuthRepository. Tidak ada akses Supabase langsung dari UI.
 */
class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState(isMockMode = repository.isMock))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        restoreSession()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            val user = try {
                repository.getCurrentUser()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            _uiState.update {
                it.copy(
                    status = if (user != null) AuthStatus.Authenticated else AuthStatus.Unauthenticated,
                    user = user
                )
            }
        }
    }

    fun signIn(email: String, password: String) {
        if (_uiState.value.isLoading) return
        val errors = AuthValidator.validateLogin(email, password)
        if (errors.hasError) {
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = null) }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = AuthFieldErrors()) }
        viewModelScope.launch {
            repository.signIn(email.trim(), password)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(isLoading = false, status = AuthStatus.Authenticated, user = user)
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.toUserMessage()) }
                }
        }
    }

    fun signUp(name: String, email: String, password: String, confirmPassword: String) {
        if (_uiState.value.isLoading) return
        val errors = AuthValidator.validateRegister(name, email, password, confirmPassword)
        if (errors.hasError) {
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = null) }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = AuthFieldErrors(), registrationSuccess = false, pendingEmailConfirmation = null) }
        viewModelScope.launch {
            repository.signUp(name.trim(), email.trim(), password)
                .onSuccess { result ->
                    when (result) {
                        is SignUpResult.SignedIn -> {
                            // Supabase dapat membuat sesi otomatis saat registrasi.
                            // Akhiri sesi tersebut sebelum kembali ke Login.
                            repository.signOut()
                                .onSuccess {
                                    _uiState.update {
                                        it.copy(
                                            isLoading = false,
                                            status = AuthStatus.Unauthenticated,
                                            user = null,
                                            registrationSuccess = true
                                        )
                                    }
                                }
                                .onFailure { error ->
                                    _uiState.update {
                                        it.copy(isLoading = false, errorMessage = error.toUserMessage())
                                    }
                                }
                        }
                        is SignUpResult.EmailConfirmationRequired -> {
                            _uiState.update {
                                it.copy(isLoading = false, pendingEmailConfirmation = result.email)
                            }
                        }
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.toUserMessage()) }
                }
        }
    }

    fun signOut() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.signOut()
                .onSuccess {
                    _uiState.update {
                        it.copy(isLoading = false, status = AuthStatus.Unauthenticated, user = null)
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.toUserMessage()) }
                }
        }
    }

    /** Dipanggil saat pengguna mengetik: hapus error kolom tersebut dan pesan umum. */
    fun clearFieldError(field: AuthField) {
        _uiState.update { it.copy(fieldErrors = it.fieldErrors.clear(field), errorMessage = null) }
    }

    /** Dipanggil saat berpindah halaman agar pesan lama tidak terbawa. */
    fun clearMessages() {
        _uiState.update {
            it.copy(errorMessage = null, fieldErrors = AuthFieldErrors(), pendingEmailConfirmation = null, registrationSuccess = false)
        }
    }

    private fun Throwable.toUserMessage(): String =
        (this as? AuthException)?.message ?: GENERIC_ERROR

    companion object {
        private const val GENERIC_ERROR = "Terjadi kendala. Periksa koneksi internet lalu coba lagi."

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { AuthViewModel(AuthRepositoryProvider.create()) }
        }
    }
}
