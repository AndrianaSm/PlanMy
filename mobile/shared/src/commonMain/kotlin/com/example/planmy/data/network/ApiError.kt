package com.example.planmy.data.network

import com.example.planmy.domain.model.ApiException
import com.example.planmy.domain.model.FieldError
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

/**
 * Builds an [ApiException] from a non-2xx response. The backend uses three error shapes:
 * - controllers: `{"error": "Evento non trovato"}` (400/404/409)
 * - framework (validation 422, auth 401, bad credentials 400): `{"errors": [{"message": "...", "field": "...", "rule": "..."}]}`
 * - unhandled exceptions: `{"message": "..."}` in production, a Youch report `{"error": {"message": ...}}` in debug.
 */
fun apiErrorFrom(status: Int, body: String, endpoint: String?): ApiException {
    val json: JsonElement? = runCatching { ApiJson.parseToJsonElement(body) }.getOrNull()
    val obj = json as? JsonObject

    val fieldErrors = (obj?.get("errors") as? JsonArray).orEmpty().mapNotNull { item ->
        val error = item as? JsonObject ?: return@mapNotNull null
        val message = error.string("message") ?: error.string("title") ?: return@mapNotNull null
        FieldError(field = error.string("field"), message = message, rule = error.string("rule"))
    }
    val backendMessage = fieldErrors.firstOrNull()?.message
        ?: obj?.string("error")
        ?: (obj?.get("error") as? JsonObject)?.string("message")
        ?: obj?.string("message")

    val kind = when (status) {
        400 -> ApiException.Kind.BadRequest
        401 -> ApiException.Kind.Unauthorized
        403 -> ApiException.Kind.Forbidden
        404 -> ApiException.Kind.NotFound
        409 -> ApiException.Kind.Conflict
        422 -> ApiException.Kind.Validation
        in 500..599 -> ApiException.Kind.Server
        else -> ApiException.Kind.Http
    }
    val message = when (kind) {
        ApiException.Kind.Validation -> fieldErrors.joinToString("\n") { it.message }.ifBlank { "Some fields are invalid." }
        ApiException.Kind.Unauthorized -> "Your session has expired. Please log in again."
        ApiException.Kind.Forbidden -> backendMessage ?: "You don’t have access to this."
        ApiException.Kind.NotFound -> backendMessage ?: "We couldn’t find that."
        ApiException.Kind.Server -> "The server ran into a problem (HTTP $status). Please try again."
        else -> backendMessage ?: "Request failed (HTTP $status)."
    }
    return ApiException(kind, status, message, fieldErrors, endpoint)
}

private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.jsonPrimitive?.contentOrNull
