package com.datereminder.data.repository

import com.datereminder.data.local.AppDatabase
import com.datereminder.data.local.UserEntity
import com.datereminder.data.remote.AuthResponse
import com.datereminder.data.remote.LoginRequest
import com.datereminder.data.remote.RetrofitClient
import com.datereminder.util.HashUtils

class AuthRepository(
    private val db: AppDatabase,
    private val prefs: PreferencesManager
) {
    suspend fun login(username: String, password: String): Result<UserInfo> {
        return try {
            val api = RetrofitClient.getApi()
            val res = api.login(LoginRequest(username, password))
            val userInfo = UserInfo(res.user.id.toString(), res.user.username, res.token)
            prefs.setUser(userInfo.id, userInfo.username, userInfo.token)
            RetrofitClient.setToken(res.token)
            syncDatesToLocal(res.user.id.toString())
            Result.success(userInfo)
        } catch (e: Exception) {
            val user = db.userDao().findByUsername(username)
            if (user != null && user.password == HashUtils.hashPassword(password)) {
                val userInfo = UserInfo(user.id, user.username, user.id)
                prefs.setUser(userInfo.id, userInfo.username, userInfo.id)
                RetrofitClient.setToken(user.id)
                Result.success(userInfo)
            } else {
                Result.failure(Exception("Invalid credentials"))
            }
        }
    }

    suspend fun register(username: String, password: String): Result<UserInfo> {
        return try {
            val api = RetrofitClient.getApi()
            val res = api.register(LoginRequest(username, password))
            val userInfo = UserInfo(res.user.id.toString(), res.user.username, res.token)
            prefs.setUser(userInfo.id, userInfo.username, userInfo.token)
            RetrofitClient.setToken(res.token)
            Result.success(userInfo)
        } catch (e: Exception) {
            val existing = db.userDao().findByUsername(username)
            if (existing != null) {
                Result.failure(Exception("Username already exists"))
            } else {
                val id = HashUtils.generateId()
                val user = UserEntity(id = id, username = username, password = HashUtils.hashPassword(password))
                db.userDao().insert(user)
                val userInfo = UserInfo(id, username, id)
                prefs.setUser(userInfo.id, userInfo.username, userInfo.id)
                RetrofitClient.setToken(id)
                Result.success(userInfo)
            }
        }
    }

    suspend fun logout() {
        try { RetrofitClient.getApi().logout() } catch (_: Exception) {}
        prefs.clearUser()
        RetrofitClient.setToken(null)
    }

    suspend fun isLoggedIn(): Boolean {
        return prefs.getToken() != null
    }

    suspend fun getCurrentUserId(): String? = prefs.getUserId()

    private suspend fun syncDatesToLocal(userId: String) {
        try {
            val dates = RetrofitClient.getApi().getDates()
            db.dateDao().deleteAllForUser(userId)
            db.dateDao().insertAll(dates.map { it.toEntity(userId) })
        } catch (_: Exception) {}
    }
}

data class UserInfo(val id: String, val username: String, val token: String)

private fun com.datereminder.data.remote.DateDto.toEntity(userId: String) =
    com.datereminder.data.local.DateEntity(
        id = id.toString(),
        userId = userId,
        title = title,
        date = date,
        type = type,
        notes = notes
    )
