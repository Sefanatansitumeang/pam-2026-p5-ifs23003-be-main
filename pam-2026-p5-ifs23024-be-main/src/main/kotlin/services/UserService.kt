package org.delcom.services

import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import org.delcom.data.DataResponse
import org.delcom.entities.User
import org.delcom.repositories.IUserRepository
import java.io.File
import java.util.*

class UserService(private val userRepository: IUserRepository) {

    suspend fun getProfile(call: ApplicationCall) {
        val userId = call.parameters["id"] ?: return call.respond(HttpStatusCode.BadRequest, "Missing userId")
        val user = userRepository.getUserById(userId)
        if (user != null) {
            call.respond(DataResponse("success", "Profile retrieved", user))
        } else {
            call.respond(HttpStatusCode.NotFound, "User not found")
        }
    }

    suspend fun updateProfile(call: ApplicationCall) {
        val id = call.parameters["id"] ?: return call.respond(HttpStatusCode.BadRequest, "Missing userId")
        val userUpdate = call.receive<User>()
        val success = userRepository.updateUser(id, userUpdate)
        if (success) {
            call.respond(DataResponse("success", "Profile updated", null))
        } else {
            call.respond(HttpStatusCode.NotFound, "User not found")
        }
    }

    suspend fun updatePassword(call: ApplicationCall) {
        val id = call.parameters["id"] ?: return call.respond(HttpStatusCode.BadRequest, "Missing userId")
        val params = call.receive<Map<String, String>>()
        
        // Android mengirim {"new":"...", "old":"..."}
        // Backend sebelumnya mengharapkan {"password":"..."}
        val newPassword = params["new"] ?: params["password"] 
            ?: return call.respond(HttpStatusCode.BadRequest, "Missing password")
        
        val success = userRepository.updatePassword(id, newPassword)
        if (success) {
            call.respond(DataResponse("success", "Password updated", null))
        } else {
            call.respond(HttpStatusCode.NotFound, "User not found")
        }
    }

    suspend fun updatePhoto(call: ApplicationCall) {
        val id = call.parameters["id"] ?: return call.respond(HttpStatusCode.BadRequest, "Missing userId")
        val multipart = call.receiveMultipart()
        var savedFilePath = ""

        try {
            multipart.forEachPart { part ->
                if (part is PartData.FileItem) {
                    // Mendukung part name "file" (umum dari Android) atau "photo"
                    if (part.name == "file" || part.name == "photo") {
                        val extension = part.originalFileName?.substringAfterLast('.', "jpg") ?: "jpg"
                        val fileName = "profile_${id}_${System.currentTimeMillis()}.$extension"
                        
                        // Folder uploads/profile dalam direktori kerja backend
                        val uploadDir = File("uploads/profile")
                        if (!uploadDir.exists()) {
                            uploadDir.mkdirs()
                        }
                        
                        val file = File(uploadDir, fileName)
                        part.streamProvider().use { input ->
                            file.outputStream().buffered().use { output ->
                                input.copyTo(output)
                            }
                        }
                        // Simpan path relatif ke database
                        savedFilePath = "uploads/profile/$fileName"
                    }
                }
                part.dispose()
            }

            if (savedFilePath.isNotEmpty()) {
                val success = userRepository.updatePhotoPath(id, savedFilePath)
                if (success) {
                    call.respond(DataResponse("success", "Photo updated successfully", mapOf("photo_path" to savedFilePath)))
                } else {
                    call.respond(HttpStatusCode.InternalServerError, DataResponse("error", "Failed to update photo path in database", null))
                }
            } else {
                call.respond(HttpStatusCode.BadRequest, DataResponse("fail", "No valid file found in request (use part 'file' or 'photo')", null))
            }
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, DataResponse("error", "Upload failed: ${e.message}", null))
        }
    }

    suspend fun getProfilePhoto(call: ApplicationCall) {
        val id = call.parameters["id"] ?: return call.respond(HttpStatusCode.BadRequest, "Missing userId")
        val user = userRepository.getUserById(id)
        
        if (user?.photoPath != null) {
            val file = File(user.photoPath)
            if (file.exists()) {
                call.respondFile(file)
            } else {
                call.respond(HttpStatusCode.NotFound, "Photo file not found on server at ${file.absolutePath}")
            }
        } else {
            call.respond(HttpStatusCode.NotFound, "User has no profile photo")
        }
    }
}
