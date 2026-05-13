package org.delcom.entities

import kotlinx.serialization.Serializable
import kotlinx.datetime.Instant

@Serializable
data class Plant(
    val id: String? = null,
    val nama: String,
    val deskripsi: String,
    val manfaat: String,
    val efekSamping: String,
    val pathGambar: String,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)
