package com.example.kurireview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.model.User
import com.example.kurireview.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isCheckingSession: Boolean = true,
    val user: User? = null,
    val error: String? = null,
    val successMessage: String? = null,
    val registrationSuccess: Boolean = false,
    val sessionCheckFailed: Boolean = false
) {
    val isAuthenticated: Boolean
        get() = user != null

    val isAdmin: Boolean
        get() = user?.isAdmin == true
}

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(AuthUiState())

    val uiState: StateFlow<AuthUiState> =
        _uiState.asStateFlow()

    init {
        checkSession()
    }

    fun checkSession() {

        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isCheckingSession = true,
                isLoading = true,
                error = null,
                sessionCheckFailed = false
            )
        }

        viewModelScope.launch {

            if (!repository.hasSession()) {
                _uiState.value = AuthUiState(
                    isCheckingSession = false
                )
                return@launch
            }

            when (val result = repository.getProfile()) {

                is ApiResult.Success -> {
                    _uiState.value = AuthUiState(
                        isCheckingSession = false,
                        user = result.data
                    )
                }

                is ApiResult.Error -> {

                    val sessionExists =
                        repository.hasSession()

                    _uiState.value = AuthUiState(
                        isCheckingSession = false,
                        sessionCheckFailed = sessionExists,
                        error = result.message
                    )
                }
            }
        }
    }

    fun login(
        email: String,
        password: String
    ) {

        if (_uiState.value.isLoading) return

        if (email.isBlank() || password.isBlank()) {
            showError("Email dan password wajib diisi")
            return
        }

        _uiState.update {
            it.copy(
                isLoading = true,
                error = null,
                successMessage = null
            )
        }

        viewModelScope.launch {

            when (
                val result = repository.login(
                    email,
                    password
                )
            ) {

                is ApiResult.Success -> {
                    _uiState.value = AuthUiState(
                        isCheckingSession = false,
                        user = result.data
                    )
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {

        if (_uiState.value.isLoading) return

        when {

            name.isBlank() ||
            email.isBlank() ||
            password.isBlank() -> {
                showError("Semua kolom wajib diisi")
                return
            }

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(email.trim()).matches() -> {
                showError("Format email tidak valid")
                return
            }

            password.codePointCount(
                0, password.length
            ) < 8 -> {
                showError("Password minimal 8 karakter")
                return
            }

            password.toByteArray(Charsets.UTF_8)
                .size > 72 -> {
                showError("Password maksimal 72 byte")
                return
            }

            password != confirmPassword -> {
                showError("Konfirmasi password tidak cocok")
                return
            }
        }

        _uiState.update {
            it.copy(
                isLoading = true,
                error = null,
                registrationSuccess = false
            )
        }

        viewModelScope.launch {

            when (
                val result = repository.register(
                    name,
                    email,
                    password
                )
            ) {

                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registrationSuccess = true,
                            successMessage =
                                "Registrasi berhasil. Silakan login."
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    fun logout() {

        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(isLoading = true, error = null)
        }

        viewModelScope.launch {

            val result = repository.logout()
            val sessionExists = repository.hasSession()

            if (sessionExists) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Sesi gagal dihapus. Coba kembali."
                    )
                }
                return@launch
            }

            _uiState.value = AuthUiState(
                isCheckingSession = false,
                successMessage =
                    if (result is ApiResult.Success) {
                        "Logout berhasil"
                    } else {
                        "Sesi lokal dihapus. Logout server belum terkonfirmasi."
                    }
            )
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(
                error = null,
                successMessage = null,
                registrationSuccess = false
            )
        }
    }

    private fun showError(message: String) {
        _uiState.update {
            it.copy(error = message)
        }
    }

    class Factory(
        private val repository: AuthRepository
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {

            if (
                modelClass.isAssignableFrom(
                    AuthViewModel::class.java
                )
            ) {
                return AuthViewModel(repository) as T
            }

            throw IllegalArgumentException(
                "Unknown ViewModel class"
            )
        }
    }
}