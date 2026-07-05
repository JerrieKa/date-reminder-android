package com.datereminder.data.ai

import com.datereminder.data.repository.PreferencesManager
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class AiService(private val prefs: PreferencesManager) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun chatCompletion(
        messages: List<Map<String, Any?>>,
        tools: List<Map<String, Any?>>? = null
    ): Result<ChatResponse> = withContext(Dispatchers.IO) {
        try {
            val apiKey = prefs.getAiApiKey()
            if (apiKey.isBlank()) {
                return@withContext Result.failure(Exception("AI API key not configured. Set it in Settings."))
            }

            val requestObj = JsonObject().apply {
                addProperty("model", "gpt-3.5-turbo")
                add("messages", gson.toJsonTree(messages))
                if (tools != null) {
                    add("tools", gson.toJsonTree(tools))
                    addProperty("tool_choice", "auto")
                }
            }

            val request = Request.Builder()
                .url("https://api.vip1129.cc/v1/chat/completions")
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(requestObj.toString().toRequestBody(mediaType))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (!response.isSuccessful) {
                return@withContext Result.failure(
                    Exception("API error ${response.code}: ${responseBody?.take(200)}")
                )
            }

            val json = gson.fromJson(responseBody, JsonObject::class.java)
            val choice = json?.getAsJsonArray("choices")?.get(0)?.asJsonObject
            val message = choice?.getAsJsonObject("message")

            val content = message?.get("content")?.asString

            val toolCalls = message?.getAsJsonArray("tool_calls")?.map { tc ->
                val obj = tc.asJsonObject
                ToolCall(
                    id = obj.get("id")?.asString ?: "",
                    functionName = obj.getAsJsonObject("function")?.get("name")?.asString ?: "",
                    arguments = obj.getAsJsonObject("function")?.get("arguments")?.asString ?: "{}"
                )
            }

            Result.success(ChatResponse(content = content, toolCalls = toolCalls))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    data class ChatResponse(
        val content: String?,
        val toolCalls: List<ToolCall>? = null
    )

    data class ToolCall(
        val id: String,
        val functionName: String,
        val arguments: String
    )
}
