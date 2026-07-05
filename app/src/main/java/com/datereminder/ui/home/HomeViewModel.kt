package com.datereminder.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.datereminder.data.local.DateEntity
import com.datereminder.data.repository.AuthRepository
import com.datereminder.data.repository.DateRepository
import com.datereminder.data.repository.PreferencesManager
import com.datereminder.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val username: String = "",
    val userInitial: String = "?",
    val dates: List<DateEntity> = emptyList(),
    val filteredDates: List<DateEntity> = emptyList(),
    val searchQuery: String = "",
    val nextText: String = "None",
    val nextTitle: String = "",
    val isLoggedOut: Boolean = false
)

class HomeViewModel(
    private val dateRepository: DateRepository,
    private val authRepository: AuthRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var userId: String = ""

    fun init() {
        viewModelScope.launch {
            userId = prefs.getUserId() ?: return@launch
            val username = prefs.getUsername() ?: "User"
            _state.value = _state.value.copy(
                username = username,
                userInitial = username.firstOrNull()?.uppercase() ?: "?"
            )
            dateRepository.getDates(userId).collect { dates ->
                val processed = dates.map { it }.sortedBy { DateUtils.getDaysUntil(it.date) }
                updateState(processed, _state.value.searchQuery)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            dateRepository.refreshFromServer(userId)
        }
    }

    private fun updateState(dates: List<DateEntity>, query: String) {
        val filtered = if (query.isBlank()) dates
        else dates.filter { d ->
            d.title.contains(query, ignoreCase = true) ||
            d.type.contains(query, ignoreCase = true) ||
            d.notes.contains(query, ignoreCase = true)
        }
        val upcoming = dates.find { DateUtils.getDaysUntil(it.date) >= 0 }
        val (nextText, nextTitle) = if (upcoming != null) {
            val d = DateUtils.getDaysUntil(upcoming.date)
            val text = when {
                d == 0 -> "Today!"
                d == 1 -> "Tomorrow"
                else -> "${d} days"
            }
            text to upcoming.title
        } else "None" to ""

        _state.value = _state.value.copy(
            dates = dates,
            filteredDates = filtered,
            nextText = nextText,
            nextTitle = nextTitle
        )
    }

    fun setSearchQuery(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
        updateState(_state.value.dates, query)
    }

    fun deleteDate(id: String) {
        viewModelScope.launch { dateRepository.deleteDate(id, userId) }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _state.value = _state.value.copy(isLoggedOut = true)
        }
    }

    class Factory(
        private val dateRepository: DateRepository,
        private val authRepository: AuthRepository,
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HomeViewModel(dateRepository, authRepository, prefs) as T
    }
}
