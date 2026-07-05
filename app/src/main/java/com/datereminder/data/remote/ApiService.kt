package com.datereminder.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("/api/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("/api/register")
    suspend fun register(@Body body: LoginRequest): AuthResponse

    @POST("/api/logout")
    suspend fun logout()

    @GET("/api/dates")
    suspend fun getDates(): List<DateDto>

    @POST("/api/dates")
    suspend fun addDate(@Body body: DateRequest): List<DateDto>

    @PUT("/api/dates/{id}")
    suspend fun updateDate(@Path("id") id: Long, @Body body: DateRequest): List<DateDto>

    @DELETE("/api/dates/{id}")
    suspend fun deleteDate(@Path("id") id: Long): List<DateDto>

    @GET("/")
    suspend fun testConnection(): ServerStatus
}

data class LoginRequest(val username: String, val password: String)

data class AuthResponse(val token: String, val user: UserDto)

data class UserDto(val id: Long, val username: String)

data class DateDto(
    val id: Long,
    val userId: Long? = null,
    val title: String,
    val date: String,
    val type: String = "other",
    val notes: String = "",
    val daysUntil: Int? = null
)

data class DateRequest(
    val title: String,
    val date: String,
    val type: String,
    val notes: String
)

data class ServerStatus(val status: String, val message: String? = null)
