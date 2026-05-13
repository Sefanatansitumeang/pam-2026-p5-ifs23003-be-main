package org.delcom

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.delcom.data.AppException
import org.delcom.data.ErrorResponse
import org.delcom.helpers.parseMessageToMap
import org.delcom.services.AuthService
import org.delcom.services.TodoService
import org.delcom.services.UserService
import org.koin.ktor.ext.inject
import java.io.File

fun Application.configureRouting() {
    val authService: AuthService by inject()
    val todoService: TodoService by inject()
    val userService: UserService by inject()

    install(StatusPages) {
        exception<AppException> { call, cause ->
            val dataMap: Map<String, List<String>> = parseMessageToMap(cause.message)
            call.respond(
                status = HttpStatusCode.fromValue(cause.code),
                message = ErrorResponse(
                    status = "fail",
                    message = if (dataMap.isEmpty()) cause.message else "Data yang dikirimkan tidak valid!",
                    data = if (dataMap.isEmpty()) null else dataMap.toString()
                )
            )
        }
        exception<Throwable> { call, cause ->
            call.respond(
                status = HttpStatusCode.fromValue(500),
                message = ErrorResponse(
                    status = "error",
                    message = cause.message ?: "Unknown error",
                    data = ""
                )
            )
        }
    }

    routing {
        get("/") {
            call.respondText("Todo API is running.")
        }

        staticFiles("/uploads", File("uploads"))

        route("/auth") {
            post("/register") { authService.register(call) }
            post("/login") { authService.login(call) }
            post("/logout") { authService.logout(call) }
            post("/refresh-token") { authService.refreshToken(call) }
        }

        route("/todos") {
            get { todoService.getTodos(call) }
            post { todoService.createTodo(call) }
            get("/stats/{userId}") { todoService.getTodoStats(call) }
            
            route("/{id}") {
                get { todoService.getTodoById(call) }
                put { todoService.updateTodo(call) }
                delete { todoService.deleteTodo(call) }
                put("/cover") { todoService.updateCover(call) }
            }
        }

        route("/profile") {
            route("/{id}") {
                get { userService.getProfile(call) }
                put { userService.updateProfile(call) }
                patch("/password") { userService.updatePassword(call) }
                put("/photo") { userService.updatePhoto(call) }
                get("/photo") { userService.getProfilePhoto(call) }
            }
        }
    }
}
