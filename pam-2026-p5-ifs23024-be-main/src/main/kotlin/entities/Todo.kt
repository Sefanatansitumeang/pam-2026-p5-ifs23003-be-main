package org.delcom.entities

import kotlinx.serialization.Serializable

@Serializable
data class Todo(
    val id: String? = null,
    val title: String,
    val description: String? = null,
    val isDone: Boolean = false,
    val urgency: String = "Low",
    val coverPath: String? = null,
    val userId: String? = null
)

@Serializable
data class TodoStats(
    val total: Long,
    val completed: Long,
    val pending: Long
)
