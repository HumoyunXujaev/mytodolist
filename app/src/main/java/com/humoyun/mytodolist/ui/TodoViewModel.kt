package com.humoyun.mytodolist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.humoyun.mytodolist.data.TodoEntity
import com.humoyun.mytodolist.data.repository.TodoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Collections
import javax.inject.Inject

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val repository: TodoRepository
) : ViewModel() {

    val todos: StateFlow<List<TodoEntity>> = repository.getAllTodos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addTodo(title: String) {
        viewModelScope.launch {
            val currentList = todos.value
            val newOrder = currentList.size
            repository.insertTodo(TodoEntity(title = title, sortOrder = newOrder))
        }
    }

    fun updateTodo(todo: TodoEntity) {
        viewModelScope.launch { repository.updateTodo(todo) }
    }

    fun deleteTodo(todo: TodoEntity) {
        viewModelScope.launch { repository.deleteTodo(todo) }
    }

    fun onItemMoved(fromPosition: Int, toPosition: Int) {
        val currentList = todos.value.toMutableList()

        if (fromPosition < toPosition) {
            for (i in fromPosition until toPosition) {
                Collections.swap(currentList, i, i + 1)
            }
        } else {
            for (i in fromPosition downTo toPosition + 1) {
                Collections.swap(currentList, i, i - 1)
            }
        }

        val updatedList = currentList.mapIndexed { index, todo ->
            todo.copy(sortOrder = index)
        }

        viewModelScope.launch {
            repository.updateTodos(updatedList)
        }
    }
}