package com.example.planmy.data.network

import com.example.planmy.domain.model.ApiException
import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.EventStatus
import com.example.planmy.domain.model.Provider
import com.example.planmy.domain.model.Session
import com.example.planmy.data.local.TokenStorage
import com.example.planmy.data.local.TokenStore
import com.example.planmy.domain.model.User
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.content.TextContent
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.serializer
import kotlin.time.TimeSource

expect fun platformHttpClient(): HttpClient

/**
 * Client for the AdonisJS API under `/api/v1`. Every method maps 1:1 to a backend route
 * (see start/routes.ts); request/response shapes are the DTOs in ApiDtos.kt.
 *
 * Protected routes (account, events, bookings, conversations) need `Authorization: Bearer <token>`
 * from login/signup; the token is attached to every request when one is stored.
 * Failures are thrown as [ApiException].
 */
class PlanMyApi(
    private val tokenStore: TokenStorage = TokenStore(),
    private val client: HttpClient = platformHttpClient(),
    private val baseUrl: String = apiBaseUrl,
    private val logger: ApiLogger = ApiLogger.Platform,
) {
    // ---- Auth & account ----

    /** POST /api/v1/auth/login → `{"data": {"user", "token"}}`. Stores the token. */
    suspend fun login(email: String, password: String): Session =
        call<AuthResponse>(HttpMethod.Post, "/api/v1/auth/login", json(LoginRequest(email, password)))
            .data.toDomain().also { tokenStore.write(it.token) }

    /** POST /api/v1/auth/signup → same envelope as login. Stores the token. */
    suspend fun signup(name: String, email: String, password: String, passwordConfirmation: String): Session =
        call<AuthResponse>(HttpMethod.Post, "/api/v1/auth/signup", json(SignupRequest(name, email, password, passwordConfirmation)))
            .data.toDomain().also { tokenStore.write(it.token) }

    /** GET /api/v1/account/profile → `{"data": user}`. */
    suspend fun profile(): User = call<ProfileResponse>(HttpMethod.Get, "/api/v1/account/profile").data.toDomain()

    /** POST /api/v1/account/logout revokes the token server-side; the local token is cleared either way. */
    suspend fun logout() {
        try {
            call<LogoutResponse>(HttpMethod.Post, "/api/v1/account/logout")
        } finally {
            tokenStore.clear()
        }
    }

    // ---- Events ----

    /** GET /api/v1/events[?status=PLANNING|CONFIRMED|CANCELLED] → root array, ordered by date. */
    suspend fun events(status: EventStatus? = null): List<Event> =
        call<EventListResponse>(HttpMethod.Get, "/api/v1/events", query = status?.let { mapOf("status" to it.name) }.orEmpty())
            .map { it.toDomain() }

    /** GET /api/v1/events/:id → event + bookings. */
    suspend fun event(id: Long): Event = call<EventDetailResponse>(HttpMethod.Get, "/api/v1/events/$id").toDomain()

    /** POST /api/v1/events → 201 with the created event at the root (no bookings, no status). */
    suspend fun createEvent(payload: CreateEventRequest): Event =
        call<EventResponse>(HttpMethod.Post, "/api/v1/events", json(payload)).toDomain()

    /** PUT /api/v1/events/:id → the updated event at the root. At least one field is required. */
    suspend fun updateEvent(id: Long, payload: UpdateEventRequest): Event =
        call<EventResponse>(HttpMethod.Put, "/api/v1/events/$id", json(payload)).toDomain()

    /** DELETE /api/v1/events/:id → 204; 409 when the event has bookings. */
    suspend fun deleteEvent(id: Long) {
        execute(HttpMethod.Delete, "/api/v1/events/$id")
    }

    // ---- Providers (public) ----

    /** GET /api/v1/providers with optional exact `category`, partial `location`, `guests`, `maxPrice` filters. */
    suspend fun providers(
        category: String? = null,
        location: String? = null,
        guests: Int? = null,
        maxPrice: Double? = null,
    ): List<Provider> = call<List<ProviderResponse>>(
        HttpMethod.Get,
        "/api/v1/providers",
        query = buildMap {
            category?.let { put("category", it) }
            location?.let { put("location", it) }
            guests?.let { put("guests", it.toString()) }
            maxPrice?.let { put("maxPrice", it.toString()) }
        },
    ).map { it.toDomain() }

    /** GET /api/v1/providers/:id. */
    suspend fun provider(id: Long): Provider = call<ProviderResponse>(HttpMethod.Get, "/api/v1/providers/$id").toDomain()

    // ---- Bookings ----

    /** POST /api/v1/events/:id/bookings → 201 with the new booking (no provider details). */
    suspend fun createBooking(eventId: Long, payload: CreateBookingRequest): CreateBookingResponse =
        call(HttpMethod.Post, "/api/v1/events/$eventId/bookings", json(payload))

    // ---- Conversations ----

    /** GET /api/v1/conversations → root array, latest message first. */
    suspend fun conversations(): List<Conversation> =
        call<List<ConversationResponse>>(HttpMethod.Get, "/api/v1/conversations").map { it.toDomain() }

    // ---- Plumbing ----

    private inline fun <reified T> json(value: T): JsonElement = ApiJson.encodeToJsonElement(value)

    /** Executes the request and decodes a 2xx body as [T]; contract violations become MalformedResponse. */
    private suspend inline fun <reified T> call(
        method: HttpMethod,
        path: String,
        body: JsonElement? = null,
        query: Map<String, String> = emptyMap(),
    ): T {
        val text = execute(method, path, body, query)
        return try {
            ApiJson.decodeFromString(serializer<T>(), text)
        } catch (e: SerializationException) {
            throw malformed(method, path, e)
        } catch (e: IllegalArgumentException) {
            throw malformed(method, path, e)
        }
    }

    private fun malformed(method: HttpMethod, path: String, cause: Exception): ApiException {
        // kotlinx messages end with "JSON input: <excerpt>", which may contain a token — keep it out of logs.
        val reason = cause.message.orEmpty().substringBefore("JSON input:").trim()
        logger.log("✗ ${method.value} $path: response does not match the expected contract: $reason")
        return ApiException(
            ApiException.Kind.MalformedResponse,
            status = null,
            message = "The server sent a response the app couldn’t read.",
            endpoint = "${method.value} $path",
            cause = cause,
        )
    }

    /** Sends the request, logs it (redacted), and returns the body text of a 2xx response. */
    private suspend fun execute(
        method: HttpMethod,
        path: String,
        body: JsonElement? = null,
        query: Map<String, String> = emptyMap(),
    ): String {
        val endpoint = "${method.value} $path"
        val token = tokenStore.read()
        val bodyText = body?.toString()
        logger.log("→ $endpoint" + (if (query.isNotEmpty()) " ?${query.keys.joinToString("&")}" else "") +
            (if (bodyText != null) " body=${redactForLog(bodyText)}" else ""))
        val started = TimeSource.Monotonic.markNow()

        val response = try {
            client.request(baseUrl + path) {
                this.method = method
                header(HttpHeaders.Accept, ContentType.Application.Json.toString())
                if (token != null) header(HttpHeaders.Authorization, "Bearer $token")
                query.forEach { (key, value) -> parameter(key, value) }
                if (bodyText != null) setBody(TextContent(bodyText, ContentType.Application.Json))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.log("✗ $endpoint: no response (${e::class.simpleName}: ${e.message})")
            throw ApiException(ApiException.Kind.Network, null, "Can’t reach PlanMy. Check your connection and try again.", endpoint = endpoint, cause = e)
        }

        val status = response.status.value
        val text = response.bodyAsText()
        logger.log("← $status $endpoint (${started.elapsedNow().inWholeMilliseconds} ms) body=${redactForLog(text)}")

        if (status !in 200..299) {
            val error = apiErrorFrom(status, text, endpoint)
            if (error.kind == ApiException.Kind.Unauthorized && token != null) tokenStore.clear()
            throw error
        }
        return text
    }
}
