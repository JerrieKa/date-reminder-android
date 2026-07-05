package com.datereminder.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.datereminder.data.repository.AuthRepository
import com.datereminder.data.repository.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLogin: Boolean = true,
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false,
    val userInfo: UserInfo? = null
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun setUsername(v: String) { _state.value = _state.value.copy(username = v) }
    fun setPassword(v: String) { _state.value = _state.value.copy(password = v) }
    fun toggleMode() { _state.value = _state.value.copy(isLogin = !_state.value.isLogin, error = null) }

    fun submit() {
        val s = _state.value
        if (s.username.isBlank() || s.password.isBlank()) {
            _state.value = s.copy(error = "Please enter username and password")
            return
        }
        if (!s.isLogin && s.password.length < 6) {
            _state.value = s.copy(error = "Password must be at least 6 characters")
            return
        }
        _state.value = s.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val result = if (s.isLogin) authRepository.login(s.username, s.password)
            else authRepository.register(s.username, s.password)
            result.fold(
                onSuccess = { user ->
                    _state.value = _state.value.copy(
                        isLoading = false, isLoggedIn = true, userInfo = user
                    )
                },
                onFailure = { e ->
                    _state.value = _state.value.copy(
                        isLoading = false, error = e.message ?: "Unknown error"
                    )
                }
            )
        }
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = LoginViewModel(authRepository) as T
    }
}
