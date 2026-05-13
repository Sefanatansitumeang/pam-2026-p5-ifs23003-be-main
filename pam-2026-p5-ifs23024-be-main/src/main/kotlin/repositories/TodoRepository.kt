package org.delcom.repositories

import org.delcom.entities.Todo
import org.delcom.entities.TodoStats
import org.delcom.tables.TodoTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.case
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class TodoRepository : ITodoRepository {
    override suspend fun getTodos(
        userId: String,
        page: Int,
        perPage: Int,
        status: String?,
        urgency: String?
    ): List<Todo> = transaction {
        val userUuid = try { UUID.fromString(userId) } catch (e: Exception) { null }
        if (userUuid == null) return@transaction emptyList()

        var query = TodoTable.selectAll().where { TodoTable.userId eq userUuid }
        
        status?.let {
            val isDoneValue = it.lowercase() == "done" || it.lowercase() == "true"
            query = query.andWhere { TodoTable.isDone eq isDoneValue }
        }
        
        urgency?.let {
            query = query.andWhere { TodoTable.urgency eq it }
        }

        // Mapping urgency to numeric values for logical sorting: High (1) > Medium (2) > Low (3)
        val urgencyOrder = case()
            .When(TodoTable.urgency eq "High", intLiteral(1))
            .When(TodoTable.urgency eq "Medium", intLiteral(2))
            .Else(intLiteral(3))

        query.orderBy(
            urgencyOrder to SortOrder.ASC,
            TodoTable.createdAt to SortOrder.DESC
        ).limit(perPage).offset(((page - 1) * perPage).toLong())
            .map { it.toTodo() }
    }

    override suspend fun getTodoById(id: String): Todo? = transaction {
        val uuid = try { UUID.fromString(id) } catch (e: Exception) { return@transaction null }
        TodoTable.selectAll().where { TodoTable.id eq uuid }
            .map { it.toTodo() }
            .singleOrNull()
    }

    override suspend fun addTodo(todo: Todo): String = transaction {
        val userUuid = try { 
            UUID.fromString(todo.userId) 
        } catch (e: Exception) { 
            throw IllegalArgumentException("Invalid or missing userId: ${todo.userId}")
        }
        
        TodoTable.insert {
            it[title] = todo.title
            it[description] = todo.description ?: ""
            it[isDone] = todo.isDone
            it[urgency] = todo.urgency
            it[coverPath] = todo.coverPath
            it[userId] = userUuid
        } get TodoTable.id
    }.toString()

    override suspend fun updateTodo(id: String, newTodo: Todo): Boolean = transaction {
        val uuid = try { UUID.fromString(id) } catch (e: Exception) { return@transaction false }
        TodoTable.update({ TodoTable.id eq uuid }) {
            it[title] = newTodo.title
            it[description] = newTodo.description ?: ""
            it[isDone] = newTodo.isDone
            it[urgency] = newTodo.urgency
            it[coverPath] = newTodo.coverPath
        } > 0
    }

    override suspend fun removeTodo(id: String): Boolean = transaction {
        val uuid = try { UUID.fromString(id) } catch (e: Exception) { return@transaction false }
        TodoTable.deleteWhere { TodoTable.id eq uuid } > 0
    }

    override suspend fun getTodoStats(userId: String): TodoStats = transaction {
        val userUuid = try { UUID.fromString(userId) } catch (e: Exception) { 
            return@transaction TodoStats(0, 0, 0)
        }
        val total = TodoTable.selectAll().where { TodoTable.userId eq userUuid }.count()
        val completed = TodoTable.selectAll().where { (TodoTable.userId eq userUuid) and (TodoTable.isDone eq true) }.count()
        val pending = total - completed
        
        TodoStats(total, completed, pending)
    }

    private fun ResultRow.toTodo() = Todo(
        id = this[TodoTable.id].toString(),
        title = this[TodoTable.title],
        description = this[TodoTable.description],
        isDone = this[TodoTable.isDone],
        urgency = this[TodoTable.urgency],
        coverPath = this[TodoTable.coverPath],
        userId = this[TodoTable.userId].toString()
    )
}
