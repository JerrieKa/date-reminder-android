package com.datereminder.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.datereminder.data.remote.RetrofitClient
import com.datereminder.data.repository.PreferencesManager
import com.datereminder.ui.theme.AppThemeDef
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val currentTheme: String = "light",
    val serverUrl: String = "http://127.0.0.1:3000",
    val serverStatus: String = "",
    val aiApiKey: String = "",
    val aiApiKeyStatus: String = "",
    val themeList: List<AppThemeDef> = AppThemeDef.entries.toList()
)

class SettingsViewModel(private val prefs: PreferencesManager) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    fun init() {
        viewModelScope.launch {
            val theme = prefs.getTheme()
            val url = prefs.getServerUrl()
            val aiKey = prefs.getAiApiKey()
            _state.value = _state.value.copy(currentTheme = theme, serverUrl = url, aiApiKey = aiKey)
        }
    }

    fun setServerUrl(v: String) {
        _state.value = _state.value.copy(serverUrl = v, serverStatus = "")
    }

    fun setAiApiKey(v: String) {
        _state.value = _state.value.copy(aiApiKey = v, aiApiKeyStatus = "")
    }

    fun selectTheme(key: String) {
        if (key == _state.value.currentTheme) return
        viewModelScope.launch {
            prefs.setTheme(key)
            _state.value = _state.value.copy(currentTheme = key)
        }
    }

    fun saveServerUrl() {
        viewModelScope.launch {
            var url = _state.value.serverUrl.trim().trimEnd('/')
            if (url.isBlank()) url = "http://127.0.0.1:3000"
            if (!url.startsWith("http://") && !url.startsWith("https://")) url = "http://$url"
            prefs.setServerUrl(url)
            RetrofitClient.setBaseUrl(url)
            _state.value = _state.value.copy(serverUrl = url, serverStatus = "Saved")
        }
    }

    fun resetServerUrl() {
        val url = "http://127.0.0.1:3000"
        viewModelScope.launch {
            prefs.setServerUrl(url)
            RetrofitClient.setBaseUrl(url)
            _state.value = _state.value.copy(serverUrl = url, serverStatus = "Reset to default")
        }
    }

    fun saveAiApiKey() {
        viewModelScope.launch {
            val key = _state.value.aiApiKey.trim()
            prefs.setAiApiKey(key)
            _state.value = _state.value.copy(aiApiKeyStatus = if (key.isNotBlank()) "Saved" else "Cleared")
        }
    }

    fun testConnection() {
        _state.value = _state.value.copy(serverStatus = "Connecting...")
        viewModelScope.launch {
            try {
                val res = RetrofitClient.getApi().testConnection()
                _state.value = _state.value.copy(serverStatus = "Connected (${res.status})")
            } catch (e: Exception) {
                _state.value = _state.value.copy(serverStatus = "Failed: ${e.message}")
            }
        }
    }

    class Factory(private val prefs: PreferencesManager) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = SettingsViewModel(prefs) as T
    }
}
