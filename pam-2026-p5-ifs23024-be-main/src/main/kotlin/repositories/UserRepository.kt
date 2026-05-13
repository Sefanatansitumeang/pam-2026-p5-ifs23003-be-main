package org.delcom.repositories

import org.delcom.entities.User
import org.delcom.tables.UserTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class UserRepository : IUserRepository {
    override suspend fun getUserById(id: String): User? = transaction {
        val uuid = try { UUID.fromString(id) } catch (e: Exception) { return@transaction null }
        UserTable.selectAll().where { UserTable.id eq uuid }
            .map { it.toUser() }
            .singleOrNull()
    }

    override suspend fun getUserByUsername(username: String): User? = transaction {
        UserTable.selectAll().where { UserTable.username eq username }
            .map { it.toUser() }
            .singleOrNull()
    }

    override suspend fun createUser(user: User): String = transaction {
        val newId = UUID.randomUUID()
        UserTable.insert {
            it[id] = newId
            it[username] = user.username
            it[password] = user.password ?: ""
            it[name] = user.name
            it[about] = user.about ?: ""
            it[photoPath] = user.photoPath
        }
        newId.toString()
    }

    override suspend fun updateUser(id: String, user: User): Boolean = transaction {
        val uuid = try { UUID.fromString(id) } catch (e: Exception) { return@transaction false }
        UserTable.update({ UserTable.id eq uuid }) {
            it[username] = user.username
            it[name] = user.name
            it[about] = user.about ?: ""
            // JANGAN update photoPath di sini agar tidak tertimpa null saat simpan profil
        } > 0
    }

    override suspend fun updatePassword(id: String, newPasswordHash: String): Boolean = transaction {
        val uuid = try { UUID.fromString(id) } catch (e: Exception) { return@transaction false }
        UserTable.update({ UserTable.id eq uuid }) {
            it[password] = newPasswordHash
        } > 0
    }

    override suspend fun updatePhotoPath(id: String, photoPath: String): Boolean = transaction {
        val uuid = try { UUID.fromString(id) } catch (e: Exception) { return@transaction false }
        UserTable.update({ UserTable.id eq uuid }) {
            it[UserTable.photoPath] = photoPath
        } > 0
    }

    private fun ResultRow.toUser() = User(
        id = this[UserTable.id].toString(),
        username = this[UserTable.username],
        password = this[UserTable.password],
        name = this[UserTable.name],
        about = this[UserTable.about],
        photoPath = this[UserTable.photoPath]
    )
}
