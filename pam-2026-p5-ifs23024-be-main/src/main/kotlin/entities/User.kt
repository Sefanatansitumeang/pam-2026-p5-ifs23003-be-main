package org.delcom.entities

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String? = null,
    val username: String,
    val password: String? = null,
    val name: String,
    val about: String? = null,
    val photoPath: String? = null
)
