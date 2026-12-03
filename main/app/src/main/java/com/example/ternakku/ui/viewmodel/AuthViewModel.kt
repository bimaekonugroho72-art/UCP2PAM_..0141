package com.example.ternakku.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.remote.Resource
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val successMessage: String? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        val error = when {
            email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email salah"
            password.isBlank() -> "Password wajib diisi"
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(errorMessage = error) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val r = repository.login(email.trim(), password)) {
                is Resource.Success -> _state.update { it.copy(isLoading = false, isSuccess = true) }
                is Resource.Error -> _state.update { it.copy(isLoading = false, errorMessage = r.message) }
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        val error = when {
            username.isBlank() -> "Username wajib diisi"
            username.trim().length < 3 -> "Username minimal 3 karakter"
            username.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email salah"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(errorMessage = error) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val r = repository.register(username.trim(), email.trim(), password)) {
                is Resource.Success -> _state.update {
                    it.copy(isLoading = false, isSuccess = true, successMessage = r.data)
                }
                is Resource.Error -> _state.update { it.copy(isLoading = false, errorMessage = r.message) }
            }
        }
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    fun clearError() = _state.update { it.copy(errorMessage = null) }
    fun consumeSuccess() = _state.update { it.copy(isSuccess = false, successMessage = null) }
}
