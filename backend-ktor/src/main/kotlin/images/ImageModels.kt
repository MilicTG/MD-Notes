package com.delminius.images

import kotlinx.serialization.Serializable

data class ImageRecord(
    val id: String,
    val filename: String,
    val originalName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val createdAt: String,
)

@Serializable
data class ImageResponse(
    val id: String,
    val url: String,
    val mimeType: String,
    val sizeBytes: Long,
    val createdAt: String,
)

fun ImageRecord.toResponse() = ImageResponse(
    id = id,
    url = "/api/images/$id",
    mimeType = mimeType,
    sizeBytes = sizeBytes,
    createdAt = createdAt,
)