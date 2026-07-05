package com.datereminder.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {

    companion object {
        private val THEME_KEY = stringPreferencesKey("theme")
        private val SERVER_URL_KEY = stringPreferencesKey("server_url")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val TOKEN_KEY = stringPreferencesKey("token")
        private val AI_API_KEY = stringPreferencesKey("ai_api_key")
    }

    val themeFlow: Flow<String> = context.dataStore.data.map { it[THEME_KEY] ?: "light" }
    val serverUrlFlow: Flow<String> = context.dataStore.data.map { it[SERVER_URL_KEY] ?: "http://127.0.0.1:3000" }
    val userIdFlow: Flow<String?> = context.dataStore.data.map { it[USER_ID_KEY] }
    val usernameFlow: Flow<String?> = context.dataStore.data.map { it[USERNAME_KEY] }
    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[TOKEN_KEY] }

    suspend fun getTheme(): String = context.dataStore.data.first()[THEME_KEY] ?: "light"
    suspend fun getServerUrl(): String = context.dataStore.data.first()[SERVER_URL_KEY] ?: "http://127.0.0.1:3000"
    suspend fun getUserId(): String? = context.dataStore.data.first()[USER_ID_KEY]
    suspend fun getToken(): String? = context.dataStore.data.first()[TOKEN_KEY]
    suspend fun getUsername(): String? = context.dataStore.data.first()[USERNAME_KEY]
    suspend fun getAiApiKey(): String = context.dataStore.data.first()[AI_API_KEY] ?: ""

    suspend fun setTheme(theme: String) {
        context.dataStore.edit { it[THEME_KEY] = theme }
    }

    suspend fun setServerUrl(url: String) {
        context.dataStore.edit { it[SERVER_URL_KEY] = url }
    }

    suspend fun setAiApiKey(key: String) {
        context.dataStore.edit { it[AI_API_KEY] = key }
    }

    suspend fun setUser(id: String, username: String, token: String) {
        context.dataStore.edit {
            it[USER_ID_KEY] = id
            it[USERNAME_KEY] = username
            it[TOKEN_KEY] = token
        }
    }

    suspend fun clearUser() {
        context.dataStore.edit {
            it.remove(USER_ID_KEY)
            it.remove(USERNAME_KEY)
            it.remove(TOKEN_KEY)
        }
    }
}
