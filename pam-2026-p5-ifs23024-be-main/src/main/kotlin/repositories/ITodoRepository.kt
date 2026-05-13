package org.delcom.repositories

import org.delcom.entities.Todo
import org.delcom.entities.TodoStats

interface ITodoRepository {
    suspend fun getTodos(
        userId: String,
        page: Int,
        perPage: Int,
        status: String?,
        urgency: String?
    ): List<Todo>
    suspend fun getTodoById(id: String): Todo?
    suspend fun addTodo(todo: Todo): String
    suspend fun updateTodo(id: String, newTodo: Todo): Boolean
    suspend fun removeTodo(id: String): Boolean
    suspend fun getTodoStats(userId: String): TodoStats
}
