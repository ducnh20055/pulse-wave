package com.example.pulsewave.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pulsewave.data.AuthRepository
import com.example.pulsewave.data.AuthUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isCheckingSession: Boolean = true,
    val isAuthenticated: Boolean = false,
    val isGuest: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentUser: AuthUser? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository(application)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        restoreSession()
    }

    fun restoreSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingSession = true) }
            val user = repository.restoreSessionAndSyncProfile()
            if (user != null) {
                _uiState.update {
                    it.copy(
                        isCheckingSession = false,
                        isAuthenticated = !user.isGuest,
                        isGuest = user.isGuest,
                        currentUser = user
                    )
                }
            } else {
                _uiState.update { it.copy(isCheckingSession = false, isAuthenticated = false, isGuest = false) }
            }
        }
    }

    fun loginWithEmail(email: String, pass: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.signInWithEmail(email, pass)
            result.fold(
                onSuccess = { user ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            isGuest = false,
                            currentUser = user,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Đăng nhập thất bại") }
                }
            )
        }
    }

    fun registerWithEmail(email: String, pass: String, fullName: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.signUpWithEmail(email, pass, fullName)
            result.fold(
                onSuccess = { user ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            isGuest = false,
                            currentUser = user,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Đăng ký thất bại") }
                }
            )
        }
    }

    fun loginWithGoogleReal(idToken: String, email: String, name: String?, picture: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.signInWithGoogleIdToken(idToken, email, name, picture)
            result.fold(
                onSuccess = { user ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            isGuest = false,
                            currentUser = user,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Đăng nhập Google thất bại") }
                }
            )
        }
    }



    fun enterAsGuest() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val user = repository.continueAsGuest()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isAuthenticated = false,
                    isGuest = true,
                    currentUser = user
                )
            }
        }
    }

    fun updateProfile(displayName: String, avatarUrl: String) {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.updateProfile(user.userId, user.email, displayName, avatarUrl, user.authProvider, "")
            result.fold(
                onSuccess = { updated ->
                    _uiState.update { it.copy(isLoading = false, currentUser = updated) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Cập nhật thất bại") }
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.signOut(getApplication())
            _uiState.update {
                AuthUiState(
                    isCheckingSession = false,
                    isAuthenticated = false,
                    isGuest = false,
                    currentUser = null
                )
            }
        }
    }
}
