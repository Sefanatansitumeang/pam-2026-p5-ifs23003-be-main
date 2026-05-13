package org.delcom.data

import kotlinx.serialization.Serializable
import org.delcom.entities.Todo

@Serializable
data class TodoRequest(
    val title: String,
    val description: String? = null,
    val isDone: Boolean = false,
    val urgency: String = "Low",
    val userId: String? = null
) {
    fun toEntity(): Todo {
        return Todo(
            title = title,
            description = description,
            isDone = isDone,
            urgency = urgency,
            userId = userId
        )
    }
}
