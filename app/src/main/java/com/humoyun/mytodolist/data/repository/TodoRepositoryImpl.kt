package com.humoyun.mytodolist.data.repository

import com.humoyun.mytodolist.data.TodoDao
import com.humoyun.mytodolist.data.TodoEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TodoRepositoryImpl @Inject constructor(
    private val todoDao: TodoDao
) : TodoRepository {

    override fun getAllTodos(): Flow<List<TodoEntity>> = todoDao.getAllTodos()

    override suspend fun insertTodo(todo: TodoEntity) = todoDao.insertTodo(todo)

    override suspend fun updateTodo(todo: TodoEntity) = todoDao.updateTodo(todo)

    override suspend fun deleteTodo(todo: TodoEntity) = todoDao.deleteTodo(todo)

    override suspend fun updateTodos(todos: List<TodoEntity>) = todoDao.updateTodos(todos)
}