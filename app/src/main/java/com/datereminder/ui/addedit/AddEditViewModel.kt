package com.datereminder.ui.addedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.datereminder.data.local.AppDatabase
import com.datereminder.data.repository.DateRepository
import com.datereminder.data.repository.PreferencesManager
import com.datereminder.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddEditUiState(
    val isEdit: Boolean = false,
    val editId: String = "",
    val title: String = "",
    val date: String = "",
    val typeIndex: Int = 4,
    val notes: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
    val types: List<TypeOption> = listOf(
        TypeOption("Birthday", "birthday"),
        TypeOption("Anniversary", "anniversary"),
        TypeOption("Deadline", "deadline"),
        TypeOption("Reminder", "reminder"),
        TypeOption("Other", "other")
    )
)

data class TypeOption(val name: String, val value: String)

class AddEditViewModel(
    private val dateRepository: DateRepository,
    private val db: AppDatabase,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditUiState())
    val state: StateFlow<AddEditUiState> = _state.asStateFlow()

    fun loadDate(dateId: String) {
        viewModelScope.launch {
            val entity = db.dateDao().getDateById(dateId)
            if (entity != null) {
                val idx = _state.value.types.indexOfFirst { it.value == entity.type }
                _state.value = _state.value.copy(
                    isEdit = true,
                    editId = entity.id,
                    title = entity.title,
                    date = entity.date,
                    typeIndex = if (idx >= 0) idx else 4,
                    notes = entity.notes
                )
            }
        }
    }

    fun setTitle(v: String) { _state.value = _state.value.copy(title = v) }
    fun setDate(v: String) { _state.value = _state.value.copy(date = v) }
    fun setTypeIndex(v: Int) { _state.value = _state.value.copy(typeIndex = v) }
    fun setNotes(v: String) { _state.value = _state.value.copy(notes = v) }

    fun save() {
        val s = _state.value
        if (s.title.isBlank() || s.date.isBlank()) {
            _state.value = s.copy(error = "Title and date are required")
            return
        }
        if (DateUtils.getDaysUntil(s.date) < 0) {
            _state.value = s.copy(error = "Cannot add past dates")
            return
        }
        _state.value = s.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val userId = prefs.getUserId() ?: run {
                _state.value = _state.value.copy(isLoading = false, error = "Not logged in")
                return@launch
            }
            val type = s.types[s.typeIndex].value
            if (s.isEdit) {
                dateRepository.updateDate(s.editId, userId, s.title, s.date, type, s.notes)
            } else {
                dateRepository.addDate(userId, s.title, s.date, type, s.notes)
            }
            _state.value = _state.value.copy(isLoading = false, saved = true)
        }
    }

    class Factory(
        private val dateRepository: DateRepository,
        private val db: AppDatabase,
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AddEditViewModel(dateRepository, db, prefs) as T
    }
}
