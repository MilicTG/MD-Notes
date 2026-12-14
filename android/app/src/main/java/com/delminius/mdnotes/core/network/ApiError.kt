package com.delminius.mdnotes.core.network

import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorDetail(
    val code: String,
    val message: String
)

@Serializable
data class ApiErrorResponse(
    val error: ApiErrorDetail
)

class ApiException(
    val statusCode: Int,
    val code: String,
    override val message: String
) : Exception(message) {
    suspend fun HttpResponse.ensureSuccess() {
        if (status.isSuccess()) return

        val parsed = runCatching { body<ApiErrorResponse>() }.getOrNull()
        throw ApiException(
            statusCode = status.value,
            code = parsed?.error?.code ?: "HTTP_${status.value}",
            message = parsed?.error?.message ?: status.description,
        )
    }
}