package com.delminius.images

import com.delminius.plugins.ApiException
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.server.request.receiveMultipart
import io.ktor.server.response.respond
import io.ktor.server.response.respondBytes
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray

private const val MAX_IMAGE_BYTES = 5L * 1024 * 1024 // 5 MB

private val ALLOWED_TYPES = mapOf(
    "image/jpeg" to "jpg",
    "image/png" to "png",
    "image/webp" to "webp",
)

fun Route.imageRoutes(repository: ImageRepository) {
    route("/api/images") {
        post {
            val multipart = call.receiveMultipart()
            var savedRecord: ImageRecord? = null

            multipart.forEachPart { part ->
                try {
                    if (part is PartData.FileItem && part.name == "file" && savedRecord == null) {
                        val mimeType = part.contentType?.withoutParameters()?.toString()
                            ?: throw ApiException(
                                HttpStatusCode.UnsupportedMediaType,
                                "UNSUPPORTED_MEDIA_TYPE",
                                "Missing image content type",
                            )

                        val extension = ALLOWED_TYPES[mimeType]
                            ?: throw ApiException(
                                HttpStatusCode.UnsupportedMediaType,
                                "UNSUPPORTED_MEDIA_TYPE",
                                "Supported image types: image/jpeg, image/png, image/webp",
                            )

                        val bytes = part.provider()
                            .readRemaining(MAX_IMAGE_BYTES + 1)
                            .readByteArray()

                        if (bytes.size > MAX_IMAGE_BYTES) {
                            throw ApiException(
                                HttpStatusCode.PayloadTooLarge,
                                "PAYLOAD_TOO_LARGE",
                                "Image exceeds maximum size of 5 MB",
                            )
                        }

                        savedRecord = repository.save(
                            originalName = part.originalFileName ?: "upload.$extension",
                            mimeType = mimeType,
                            extension = extension,
                            bytes = bytes,
                        )
                    }
                } finally {
                    part.dispose()
                }
            }

            val record = savedRecord
                ?: throw ApiException(
                    HttpStatusCode.BadRequest,
                    "VALIDATION_ERROR",
                    "Missing 'file' field in multipart request",
                )

            call.respond(HttpStatusCode.Created, record.toResponse())
        }

        get("/{id}") {
            val id = call.parameters["id"]
                ?: throw ApiException(HttpStatusCode.BadRequest, "VALIDATION_ERROR", "Missing image id")

            val record = repository.findById(id)
                ?: throw ApiException(HttpStatusCode.NotFound, "NOT_FOUND", "Image not found")

            val file = repository.readFile(record)
                ?: throw ApiException(HttpStatusCode.NotFound, "NOT_FOUND", "Image file not found")

            call.respondBytes(
                bytes = file.readBytes(),
                contentType = ContentType.parse(record.mimeType),
            )
        }

        delete("/{id}") {
            val id = call.parameters["id"]
                ?: throw ApiException(HttpStatusCode.BadRequest, "VALIDATION_ERROR", "Missing image id")

            if (!repository.delete(id)) {
                throw ApiException(HttpStatusCode.NotFound, "NOT_FOUND", "Image not found")
            }

            call.respond(HttpStatusCode.NoContent)
        }
    }
}