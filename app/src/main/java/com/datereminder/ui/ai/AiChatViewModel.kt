package com.datereminder.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.datereminder.data.ai.AiService
import com.datereminder.data.local.AppDatabase
import com.datereminder.data.repository.DateRepository
import com.datereminder.data.repository.PreferencesManager
import com.datereminder.util.DateUtils
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatMessage(
    val role: String,
    val content: String,
    val isError: Boolean = false
)

data class AiChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false
)

class AiChatViewModel(
    private val aiService: AiService,
    private val dateRepository: DateRepository,
    private val db: AppDatabase,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow(AiChatUiState())
    val state: StateFlow<AiChatUiState> = _state.asStateFlow()

    private val gson = Gson()
    private var userId: String = ""

    private val toolDefinitions = listOf(
        mapOf(
            "type" to "function",
            "function" to mapOf(
                "name" to "add_date",
                "description" to "Add a new important date reminder for the user",
                "parameters" to mapOf(
                    "type" to "object",
                    "properties" to mapOf(
                        "title" to mapOf(
                            "type" to "string",
                            "description" to "Title/name of the date reminder"
                        ),
                        "date" to mapOf(
                            "type" to "string",
                            "description" to "Date in YYYY-MM-DD format"
                        ),
                        "type" to mapOf(
                            "type" to "string",
                            "enum" to listOf("birthday", "anniversary", "deadline", "reminder", "other"),
                            "description" to "Category type of the date"
                        ),
                        "notes" to mapOf(
                            "type" to "string",
                            "description" to "Optional notes or description"
                        )
                    ),
                    "required" to listOf("title", "date")
                )
            )
        ),
        mapOf(
            "type" to "function",
            "function" to mapOf(
                "name" to "find_dates",
                "description" to "Search through saved dates to find matching entries",
                "parameters" to mapOf(
                    "type" to "object",
                    "properties" to mapOf(
                        "query" to mapOf(
                            "type" to "string",
                            "description" to "Search text to match against title, notes, or type. Use empty string to list all dates."
                        )
                    ),
                    "required" to listOf("query")
                )
            )
        )
    )

    fun init() {
        viewModelScope.launch {
            userId = prefs.getUserId() ?: ""
        }
    }

    fun setInputText(text: String) {
        _state.value = _state.value.copy(inputText = text)
    }

    fun sendMessage() {
        val text = _state.value.inputText.trim()
        if (text.isBlank() || _state.value.isLoading) return

        val userMsg = ChatMessage(role = "user", content = text)
        _state.value = _state.value.copy(
            inputText = "",
            isLoading = true,
            messages = _state.value.messages + userMsg
        )

        viewModelScope.launch {
            processMessage()
        }
    }

    private suspend fun processMessage() {
        val uid = prefs.getUserId() ?: ""
        userId = uid
        val dates = if (uid.isNotBlank()) db.dateDao().getDatesByUserList(uid) else emptyList()

        val systemPrompt = buildSystemPrompt(dates)
        val messages = mutableListOf<Map<String, Any?>>(
            mapOf("role" to "system", "content" to systemPrompt)
        )

        val history = _state.value.messages.takeLast(20)
        for (msg in history) {
            messages.add(mapOf("role" to msg.role, "content" to msg.content))
        }

        val result = processWithTools(messages, maxTurns = 5)

        result.fold(
            onSuccess = { response ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    messages = _state.value.messages + ChatMessage(role = "assistant", content = response)
                )
            },
            onFailure = { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    messages = _state.value.messages + ChatMessage(
                        role = "assistant",
                        content = error.message ?: "Something went wrong. Please try again.",
                        isError = true
                    )
                )
            }
        )
    }

    private suspend fun processWithTools(
        messages: MutableList<Map<String, Any?>>,
        maxTurns: Int
    ): Result<String> {
        if (maxTurns <= 0) {
            return Result.success("I've completed the operations. What else can I help you with?")
        }

        val response = aiService.chatCompletion(messages, toolDefinitions)
        return response.mapCatching { chatResponse ->
            val toolCalls = chatResponse.toolCalls
            if (toolCalls.isNullOrEmpty()) {
                chatResponse.content ?: "I'm not sure how to help with that."
            } else {
                messages.add(mapOf(
                    "role" to "assistant",
                    "content" to null,
                    "tool_calls" to toolCalls.map { tc ->
                        mapOf(
                            "id" to tc.id,
                            "type" to "function",
                            "function" to mapOf(
                                "name" to tc.functionName,
                                "arguments" to tc.arguments
                            )
                        )
                    }
                ))

                for (tc in toolCalls) {
                    val resultJson = executeToolCall(tc.functionName, tc.arguments)
                    messages.add(mapOf(
                        "role" to "tool",
                        "tool_call_id" to tc.id,
                        "content" to resultJson
                    ))
                }

                val finalResult = processWithTools(messages, maxTurns - 1)
                finalResult.getOrElse { e -> "Error: ${e.message}" }
            }
        }
    }

    private suspend fun executeToolCall(functionName: String, argumentsJson: String): String {
        return try {
            val args = gson.fromJson(argumentsJson, JsonObject::class.java)
            when (functionName) {
                "add_date" -> {
                    val title = args.get("title")?.asString ?: return """{"error":"Missing title"}"""
                    val date = args.get("date")?.asString ?: return """{"error":"Missing date"}"""
                    val type = args.get("type")?.asString ?: "other"
                    val notes = args.get("notes")?.asString ?: ""
                    val uid = prefs.getUserId()
                    if (uid != null) {
                        dateRepository.addDate(uid, title, date, type, notes)
                        gson.toJson(mapOf("success" to true, "title" to title, "date" to date, "type" to type))
                    } else {
                        """{"error":"Not logged in"}"""
                    }
                }
                "find_dates" -> {
                    val query = args.get("query")?.asString ?: ""
                    val uid = prefs.getUserId()
                    if (uid == null) return """{"error":"Not logged in"}"""
                    val dates = db.dateDao().getDatesByUserList(uid)
                    val filtered = if (query.isBlank()) dates
                    else dates.filter { d ->
                        d.title.contains(query, ignoreCase = true) ||
                        d.notes.contains(query, ignoreCase = true) ||
                        d.type.contains(query, ignoreCase = true)
                    }
                    gson.toJson(filtered.sortedBy { DateUtils.getDaysUntil(it.date) }.map { d ->
                        mapOf(
                            "id" to d.id,
                            "title" to d.title,
                            "date" to d.date,
                            "type" to d.type,
                            "notes" to d.notes,
                            "daysUntil" to DateUtils.getDaysUntil(d.date),
                            "daysText" to DateUtils.getDaysText(DateUtils.getDaysUntil(d.date))
                        )
                    })
                }
                else -> """{"error":"Unknown function: $functionName"}"""
            }
        } catch (e: Exception) {
            gson.toJson(mapOf("error" to e.message))
        }
    }

    private fun buildSystemPrompt(dates: List<com.datereminder.data.local.DateEntity>): String {
        val dateStr = if (dates.isEmpty()) {
            "No dates saved yet."
        } else {
            dates.sortedBy { it.date }.joinToString("\n") { d ->
                val days = DateUtils.getDaysUntil(d.date)
                val daysText = DateUtils.getDaysText(days)
                val notes = if (d.notes.isNotBlank()) " - notes: ${d.notes}" else ""
                "- ${d.title} on ${d.date} ($daysText, type: ${d.type})$notes"
            }
        }

        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        return buildString {
            appendLine("You are a helpful AI assistant for a Date Reminder app. Help users manage their important dates.")
            appendLine()
            appendLine("Current date: $today")
            appendLine()
            appendLine("User's saved dates:")
            appendLine(dateStr)
            appendLine()
            appendLine("Tools:")
            appendLine("1. add_date(title, date, type, notes) - Add a new date. type: birthday/anniversary/deadline/reminder/other")
            appendLine("2. find_dates(query) - Search saved dates by title, notes, or type. Empty query returns all dates.")
            appendLine()
            appendLine("Always confirm what you added or summarize what you found. Be friendly and helpful.")
            appendLine("When the user asks about upcoming dates, use find_dates to look them up.")
        }
    }

    class Factory(
        private val aiService: AiService,
        private val dateRepository: DateRepository,
        private val db: AppDatabase,
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AiChatViewModel(aiService, dateRepository, db, prefs) as T
    }
}
