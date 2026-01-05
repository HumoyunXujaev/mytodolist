package com.humoyun.mytodolist.data.repository

import com.humoyun.mytodolist.data.TodoEntity
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun getAllTodos(): Flow<List<TodoEntity>>
    suspend fun insertTodo(todo: TodoEntity)
    suspend fun updateTodo(todo: TodoEntity)
    suspend fun deleteTodo(todo: TodoEntity)
    suspend fun updateTodos(todos: List<TodoEntity>)
}