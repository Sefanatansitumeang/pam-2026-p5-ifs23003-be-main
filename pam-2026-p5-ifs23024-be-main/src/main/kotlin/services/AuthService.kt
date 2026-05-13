package org.delcom.services

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import org.delcom.data.DataResponse
import org.delcom.entities.User
import org.delcom.repositories.IUserRepository
import java.util.*

class AuthService(private val userRepository: IUserRepository) {

    suspend fun register(call: ApplicationCall) {
        // Gunakan Map untuk menerima request register agar lebih fleksibel 
        // jika ada field yang tidak ada di entity User
        val request = call.receive<Map<String, String>>()
        val name = request["name"] ?: ""
        val username = request["username"] ?: ""
        val password = request["password"] ?: ""

        if (userRepository.getUserByUsername(username) != null) {
            return call.respond(HttpStatusCode.Conflict, DataResponse("fail", "Username already exists", null))
        }
        
        val userId = userRepository.createUser(User(name = name, username = username, password = password))
        call.respond(HttpStatusCode.Created, DataResponse("success", "User registered successfully", mapOf("userId" to userId)))
    }

    suspend fun login(call: ApplicationCall) {
        // PERBAIKAN: Gunakan Map atau class khusus RequestLogin, jangan gunakan entity User 
        // karena entity User mungkin memiliki field wajib (seperti 'name') yang tidak dikirim saat login.
        try {
            val request = call.receive<Map<String, String>>()
            val username = request["username"] ?: ""
            val password = request["password"] ?: ""

            val user = userRepository.getUserByUsername(username)
            
            if (user != null && user.password == password) {
                val authToken = "mock-token-${user.id}"
                val refreshToken = "mock-refresh-token-${user.id}"
                
                call.respond(DataResponse("success", "Login successful", mapOf(
                    "authToken" to authToken,
                    "refreshToken" to refreshToken,
                    "userId" to user.id
                )))
            } else {
                call.respond(HttpStatusCode.Unauthorized, DataResponse("fail", "Invalid username or password", null))
            }
        } catch (e: Exception) {
            call.respond(HttpStatusCode.BadRequest, DataResponse("error", "Failed to parse login request: ${e.message}", null))
        }
    }

    suspend fun refreshToken(call: ApplicationCall) {
        val params = call.receive<Map<String, String>>()
        val refreshToken = params["refreshToken"] ?: return call.respond(HttpStatusCode.BadRequest, "Missing refresh token")
        
        if (refreshToken.startsWith("mock-refresh-token-")) {
            val userId = refreshToken.removePrefix("mock-refresh-token-")
            val newAuthToken = "mock-token-$userId"
            val newRefreshToken = "mock-refresh-token-$userId"
            
            call.respond(DataResponse("success", "Token refreshed", mapOf(
                "authToken" to newAuthToken,
                "refreshToken" to newRefreshToken,
                "userId" to userId
            )))
        } else {
            call.respond(HttpStatusCode.Unauthorized, DataResponse("fail", "Invalid refresh token", null))
        }
    }

    suspend fun logout(call: ApplicationCall) {
        call.respond(DataResponse("success", "Logged out successfully", null))
    }
}
