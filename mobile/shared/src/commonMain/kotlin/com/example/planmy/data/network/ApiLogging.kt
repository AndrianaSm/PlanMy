package com.example.planmy.data.network

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Writes one line to the platform log (Logcat tag "PlanMyApi" / NSLog). */
expect fun platformDebugLog(message: String)

/** True for debuggable builds only, so request logs never ship in release builds. */
expect fun isDebugBuild(): Boolean

/** Logs `METHOD /path → status` plus redacted bodies. Swap in tests to capture output. */
fun interface ApiLogger {
    fun log(message: String)

    companion object {
        val Platform = ApiLogger { if (isDebugBuild()) platformDebugLog(it) }
        val None = ApiLogger { }
    }
}

private val secretKeys = setOf("password", "passwordconfirmation", "token", "accesstoken", "refreshtoken", "authorization")
private const val MAX_LOGGED_BODY = 2_000

/**
 * Returns [body] safe to log: secret fields (passwords, tokens) become `"***"` and email
 * addresses are masked, at any depth. Non-JSON bodies are only shown as their length.
 */
fun redactForLog(body: String?): String {
    if (body.isNullOrEmpty()) return "<empty>"
    val element = runCatching { ApiJson.parseToJsonElement(body) }.getOrNull()
        ?: return "<non-JSON body, ${body.length} chars>"
    return redact(element).toString().let { if (it.length > MAX_LOGGED_BODY) it.take(MAX_LOGGED_BODY) + "…(truncated)" else it }
}

private fun redact(element: JsonElement, key: String? = null): JsonElement = when {
    key != null && key.lowercase() in secretKeys -> JsonPrimitive("***")
    element is JsonObject -> JsonObject(element.mapValues { (k, v) -> redact(v, k) })
    element is JsonArray -> JsonArray(element.map { redact(it) })
    key.equals("email", ignoreCase = true) && element is JsonPrimitive && element.isString -> JsonPrimitive(maskEmail(element.content))
    else -> element
}

private fun maskEmail(email: String): String {
    val at = email.indexOf('@')
    return if (at <= 0) "***" else email.first() + "***" + email.substring(at)
}
