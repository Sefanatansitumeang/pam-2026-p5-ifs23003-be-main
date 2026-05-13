package org.delcom.tables

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.kotlin.datetime.CurrentDateTime
import org.jetbrains.exposed.sql.kotlin.datetime.datetime

object TodoTable : UUIDTable("todos") {
    val title = varchar("title", 255)
    val description = text("description").nullable()
    val isDone = bool("is_done").default(false)
    val urgency = varchar("urgency", 20).default("Low") // Low, Medium, High
    val coverPath = varchar("cover_path", 255).nullable()
    val userId = reference("user_id", UserTable)
    val createdAt = datetime("created_at").defaultExpression(CurrentDateTime)
    val updatedAt = datetime("updated_at").defaultExpression(CurrentDateTime)
}
