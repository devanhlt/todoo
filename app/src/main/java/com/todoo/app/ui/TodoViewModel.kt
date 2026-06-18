package com.todoo.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.todoo.app.data.RepeatUnit
import com.todoo.app.data.TodoEntity
import com.todoo.app.repository.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoViewModel(
    private val repository: TodoRepository,
) : ViewModel() {
    val activeTodos: StateFlow<List<TodoEntity>> = repository.activeTodos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val doneTodos: StateFlow<List<TodoEntity>> = repository.doneTodos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _pendingReminderTodo = MutableStateFlow<TodoEntity?>(null)
    val pendingReminderTodo: StateFlow<TodoEntity?> = _pendingReminderTodo.asStateFlow()

    init {
        viewModelScope.launch {
            repository.processRepeats()
        }
    }

    fun addTodo(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val todo = repository.addTodo(title)
            _pendingReminderTodo.value = todo
        }
    }

    fun confirmReminder(hour: Int, minute: Int) {
        val todo = _pendingReminderTodo.value ?: return
        viewModelScope.launch {
            repository.setReminder(todo, hour, minute)
            _pendingReminderTodo.value = null
        }
    }

    fun skipReminder() {
        _pendingReminderTodo.value = null
    }

    fun toggleTodo(todo: TodoEntity) {
        viewModelScope.launch {
            repository.toggleTodo(todo)
        }
    }

    fun updateTodo(todo: TodoEntity, title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.updateTitle(todo, title)
        }
    }

    fun setRepeat(todo: TodoEntity, interval: Int, unit: RepeatUnit) {
        viewModelScope.launch {
            repository.setRepeat(todo, interval, unit)
        }
    }

    fun clearRepeat(todo: TodoEntity) {
        viewModelScope.launch {
            repository.clearRepeat(todo)
        }
    }

    fun deleteTodo(id: Long) {
        viewModelScope.launch {
            repository.deleteTodo(id)
        }
    }

    class Factory(
        private val repository: TodoRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodoViewModel(repository) as T
        }
    }
}
