package org.delcom.helpers

import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

suspend fun <T> suspendTransaction(block: Transaction.() -> T): T =
    newSuspendedTransaction(Dispatchers.IO, statement = block)

// Commented out unused/missing DAO mappings to allow compilation
/*
fun daoToModel(dao: PlantDAO) = Plant(
    id = dao.id.value.toString(),
    nama = dao.nama,
    pathGambar = dao.pathGambar,
    deskripsi = dao.deskripsi,
    manfaat = dao.manfaat,
    efekSamping = dao.efekSamping,
    createdAt = dao.createdAt,
    updatedAt = dao.updatedAt
)

fun daoToModel(dao: MovieDAO) = Movie(
    id = dao.id.value.toString(),
    title = dao.title,
    director = dao.director,
    releaseYear = dao.releaseYear,
    genre = dao.genre,
    rating = dao.rating,
    description = dao.description ?: "",
    posterPath = dao.posterPath ?: "",
    createdAt = dao.createdAt.toInstant(TimeZone.UTC),
    updatedAt = dao.updatedAt.toInstant(TimeZone.UTC)
)
*/
