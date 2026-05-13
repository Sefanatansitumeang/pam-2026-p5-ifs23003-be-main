package org.delcom.repositories

import org.delcom.entities.User

interface IUserRepository {
    suspend fun getUserById(id: String): User?
    suspend fun getUserByUsername(username: String): User?
    suspend fun createUser(user: User): String
    suspend fun updateUser(id: String, user: User): Boolean
    suspend fun updatePassword(id: String, newPasswordHash: String): Boolean
    suspend fun updatePhotoPath(id: String, photoPath: String): Boolean
}
