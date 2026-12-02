package com.delminius.images

import org.jetbrains.exposed.v1.core.Table

object ImagesTable : Table(name = "images") {
    val id = varchar(name = "id", length = 36)
    val filename = varchar(name = "filename", length = 64)
    val originalName = varchar("original_name", 255)
    val mimeType = varchar("mime_type", 64)
    val sizeBytes = long("size_bytes")
    val createdAt = varchar("created_at", 64)

    override val primaryKey = PrimaryKey(id)
}