package org.delcom.services

import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.utils.io.jvm.javaio.*
import org.delcom.data.DataResponse
import org.delcom.data.TodoRequest
import org.delcom.entities.Todo
import org.delcom.repositories.ITodoRepository
import java.io.File
import java.util.*

class TodoService(private val todoRepository: ITodoRepository) {

    suspend fun getTodos(call: ApplicationCall) {
        val userId = call.request.queryParameters["userId"] ?: return call.respond(HttpStatusCode.BadRequest, DataResponse("fail", "Missing userId", null))
        val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
        val perPage = call.request.queryParameters["perPage"]?.toIntOrNull() ?: 10
        val status = call.request.queryParameters["status"]
        val urgency = call.request.queryParameters["urgency"]

        val todos = todoRepository.getTodos(userId, page, perPage, status, urgency)
        call.respond(DataResponse("success", "Todos retrieved successfully", mapOf("todos" to todos)))
    }

    suspend fun getTodoById(call: ApplicationCall) {
        val id = call.parameters["id"] ?: return call.respond(HttpStatusCode.BadRequest, DataResponse("fail", "Missing id", null))
        val todo = todoRepository.getTodoById(id)
        if (todo != null) {
            call.respond(DataResponse("success", "Todo retrieved successfully", mapOf("todo" to todo)))
        } else {
            call.respond(HttpStatusCode.NotFound, DataResponse("fail", "Todo not found", null))
        }
    }

    suspend fun getTodoStats(call: ApplicationCall) {
        val userId = call.parameters["userId"] ?: return call.respond(HttpStatusCode.BadRequest, DataResponse("fail", "Missing userId", null))
        val stats = todoRepository.getTodoStats(userId)
        call.respond(DataResponse("success", "Todo statistics retrieved successfully", stats))
    }

    suspend fun createTodo(call: ApplicationCall) {
        try {
            val request = call.receive<TodoRequest>()
            val todo = request.toEntity()
            
            // Ambil userId dari query parameters jika tidak ada di body
            val queryUserId = call.request.queryParameters["userId"]
            val userId = todo.userId ?: queryUserId ?: return call.respond(
                HttpStatusCode.BadRequest, 
                DataResponse("fail", "Missing userId", null)
            )

            val id = todoRepository.addTodo(todo.copy(userId = userId))
            call.respond(HttpStatusCode.Created, DataResponse("success", "Todo created", mapOf("todoId" to id)))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.BadRequest, DataResponse("error", "Failed to parse todo request: ${e.message}", null))
        }
    }

    suspend fun updateTodo(call: ApplicationCall) {
        val id = call.parameters["id"] ?: return call.respond(HttpStatusCode.BadRequest, DataResponse("fail", "Missing id", null))
        try {
            val request = call.receive<TodoRequest>()
            val todo = request.toEntity()

            val success = todoRepository.updateTodo(id, todo)
            if (success) {
                call.respond(DataResponse("success", "Todo updated", null))
            } else {
                call.respond(HttpStatusCode.NotFound, DataResponse("fail", "Todo not found", null))
            }
        } catch (e: Exception) {
            call.respond(HttpStatusCode.BadRequest, DataResponse("error", "Failed to parse update request: ${e.message}", null))
        }
    }

    suspend fun updateCover(call: ApplicationCall) {
        val id = call.parameters["id"] ?: return call.respond(HttpStatusCode.BadRequest, "Missing id")
        val multipart = call.receiveMultipart()
        var savedFilePath = ""

        try {
            multipart.forEachPart { part ->
                if (part is PartData.FileItem) {
                    val fileName = "todo_${id}_${System.currentTimeMillis()}.jpg"
                    val uploadDir = File("uploads/todos")
                    if (!uploadDir.exists()) uploadDir.mkdirs()
                    
                    val file = File(uploadDir, fileName)
                    part.provider().toInputStream().use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    savedFilePath = "uploads/todos/$fileName"
                }
                part.dispose()
            }

            if (savedFilePath.isNotEmpty()) {
                val currentTodo = todoRepository.getTodoById(id)
                if (currentTodo != null) {
                    val success = todoRepository.updateTodo(id, currentTodo.copy(coverPath = savedFilePath))
                    if (success) {
                        call.respond(DataResponse("success", "Cover updated successfully", null))
                    } else {
                        call.respond(HttpStatusCode.InternalServerError, "Failed to update database")
                    }
                } else {
                    call.respond(HttpStatusCode.NotFound, "Todo not found")
                }
            } else {
                call.respond(HttpStatusCode.BadRequest, "No file uploaded")
            }
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, "Upload failed: ${e.message}")
        }
    }

    suspend fun deleteTodo(call: ApplicationCall) {
        val id = call.parameters["id"] ?: return call.respond(HttpStatusCode.BadRequest, DataResponse("fail", "Missing id", null))
        val success = todoRepository.removeTodo(id)
        if (success) {
            call.respond(DataResponse("success", "Todo deleted", null))
        } else {
            call.respond(HttpStatusCode.NotFound, DataResponse("fail", "Todo not found", null))
        }
    }
}
