package com.delminius.images

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.io.File
import java.time.Instant
import java.util.UUID

class ImageRepository(
    private val uploadDir: File = File("data/uploads")
) {
    init {
        uploadDir.mkdirs()
    }

    fun save(
        originalName: String,
        mimeType: String,
        extension: String,
        bytes: ByteArray
    ): ImageRecord {
        val id = UUID.randomUUID().toString()
        val filename = "$id.$extension"
        val now = Instant.now().toString()

        File(uploadDir, filename).writeBytes(bytes)

        return transaction {
            ImagesTable.insert {
                it[ImagesTable.id] = id
                it[ImagesTable.filename] = filename
                it[ImagesTable.originalName] = originalName
                it[ImagesTable.mimeType] = mimeType
                it[sizeBytes] = bytes.size.toLong()
                it[createdAt] = now
            }

            ImageRecord(
                id = id,
                filename = filename,
                originalName = originalName,
                mimeType = mimeType,
                sizeBytes = bytes.size.toLong(),
                createdAt = now,
            )
        }
    }

    fun findById(id: String): ImageRecord? = transaction {
        ImagesTable
            .selectAll()
            .where { ImagesTable.id eq id }
            .singleOrNull()
            ?.toImageRecord()
    }

    fun readFile(record: ImageRecord): File? {
        val file = File(uploadDir, record.filename)
        return if (file.exists()) file else null
    }

    fun delete(id: String): Boolean {
        val record = findById(id) ?: return false
        File(uploadDir, record.filename).delete()

        return transaction {
            ImagesTable.deleteWhere { ImagesTable.id eq id } > 0
        }
    }

    private fun ResultRow.toImageRecord() = ImageRecord(
        id = this[ImagesTable.id],
        filename = this[ImagesTable.filename],
        originalName = this[ImagesTable.originalName],
        mimeType = this[ImagesTable.mimeType],
        sizeBytes = this[ImagesTable.sizeBytes],
        createdAt = this[ImagesTable.createdAt],
    )
}