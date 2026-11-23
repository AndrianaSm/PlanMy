package com.example.planmy.data.network

import com.example.planmy.domain.model.ApiException
import com.example.planmy.domain.model.EventStatus
import com.example.planmy.data.local.TokenStorage
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class MemoryTokenStore(var token: String? = null) : TokenStorage {
    override fun read() = token
    override fun write(token: String) { this.token = token }
    override fun clear() { token = null }
}

/** PlanMyApi against a mock engine: paths, headers, token handling, errors and log redaction. */
class PlanMyApiTest {
    private val tokens = MemoryTokenStore()
    private val logs = mutableListOf<String>()
    private val requests = mutableListOf<HttpRequestData>()

    private fun api(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) = PlanMyApi(
        tokenStore = tokens,
        client = HttpClient(MockEngine { request -> requests += request; handler(request) }),
        baseUrl = "http://api.test",
        logger = ApiLogger { logs += it },
    )

    private fun MockRequestHandleScope.json(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        respond(body, status, headersOf(HttpHeaders.ContentType, "application/json; charset=utf-8"))

    private fun HttpRequestData.bodyText() = (body as TextContent).text

    @Test
    fun loginPostsCredentialsAndStoresToken() = runTest {
        val session = api { json(Fixtures.AUTH_RESPONSE) }.login("andri@example.com", "secret-pass")

        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("http://api.test/api/v1/auth/login", request.url.toString())
        assertEquals("""{"email":"andri@example.com","password":"secret-pass"}""", request.bodyText())
        assertNull(request.headers[HttpHeaders.Authorization], "login must not send a stale token")
        assertEquals(Fixtures.TOKEN, tokens.token)
        assertEquals(6L, session.user.id)
    }

    @Test
    fun signupUsesSameEnvelopeAndStoresToken() = runTest {
        api { json(Fixtures.AUTH_RESPONSE) }.signup("Andriana", "andri@example.com", "password1", "password1")
        assertEquals("/api/v1/auth/signup", requests.single().url.encodedPath)
        assertEquals(Fixtures.TOKEN, tokens.token)
    }

    @Test
    fun protectedRequestsSendBearerToken() = runTest {
        tokens.token = Fixtures.TOKEN
        val user = api { json(Fixtures.PROFILE_RESPONSE) }.profile()
        assertEquals("Bearer ${Fixtures.TOKEN}", requests.single().headers[HttpHeaders.Authorization])
        assertEquals("Andriana", user.name)
    }

    @Test
    fun createEventPostsRequestAndDecodesCreatedResponse() = runTest {
        tokens.token = Fixtures.TOKEN
        val event = api { json(Fixtures.EVENT_CREATED, HttpStatusCode.Created) }
            .createEvent(CreateEventRequest("Birthday", "Party", "2026-11-05", "18:00", "Fribourg", 12, 100.0))

        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("/api/v1/events", request.url.encodedPath)
        assertEquals(
            """{"name":"Birthday","eventType":"Party","date":"2026-11-05","time":"18:00","location":"Fribourg","guests":12,"budget":100.0}""",
            request.bodyText(),
        )
        assertEquals(3L, event.id)
        assertEquals(EventStatus.PLANNING, event.status)
    }

    @Test
    fun eventsSendsStatusFilterAsQuery() = runTest {
        tokens.token = Fixtures.TOKEN
        val events = api { json(Fixtures.EVENT_LIST) }.events(EventStatus.CONFIRMED)
        assertEquals("CONFIRMED", requests.single().url.parameters["status"])
        assertEquals(2, events.size)
    }

    @Test
    fun deleteAcceptsEmpty204() = runTest {
        tokens.token = Fixtures.TOKEN
        api { respond("", HttpStatusCode.NoContent) }.deleteEvent(3)
        assertEquals(HttpMethod.Delete, requests.single().method)
        assertEquals("/api/v1/events/3", requests.single().url.encodedPath)
    }

    @Test
    fun createBookingDecodesControllerResponse() = runTest {
        tokens.token = Fixtures.TOKEN
        val booking = api { json(Fixtures.BOOKING_CREATED, HttpStatusCode.Created) }.createBooking(3, CreateBookingRequest(1, "2026-11-05", 1800.0))
        assertEquals("/api/v1/events/3/bookings", requests.single().url.encodedPath)
        assertEquals(1L, booking.id)
    }

    @Test
    fun validationErrorExposesFieldErrors() = runTest {
        val error = assertFailsWith<ApiException> {
            api { json(Fixtures.VALIDATION_ERROR, HttpStatusCode.UnprocessableEntity) }.signup("A", "a@example.com", "short", "other")
        }
        assertEquals(ApiException.Kind.Validation, error.kind)
        assertEquals(422, error.status)
        assertEquals(listOf("password", "passwordConfirmation"), error.fieldErrors.map { it.field })
        assertTrue(error.message!!.contains("at least 8 characters"))
        assertNull(tokens.token)
    }

    @Test
    fun invalidCredentialsIsBadRequestWithBackendMessage() = runTest {
        val error = assertFailsWith<ApiException> { api { json(Fixtures.INVALID_CREDENTIALS, HttpStatusCode.BadRequest) }.login("a@example.com", "wrong") }
        assertEquals(ApiException.Kind.BadRequest, error.kind)
        assertEquals("Invalid user credentials", error.message)
    }

    @Test
    fun unauthorizedClearsStoredToken() = runTest {
        tokens.token = Fixtures.TOKEN
        val error = assertFailsWith<ApiException> { api { json(Fixtures.UNAUTHORIZED, HttpStatusCode.Unauthorized) }.events() }
        assertEquals(ApiException.Kind.Unauthorized, error.kind)
        assertNull(tokens.token)
    }

    @Test
    fun controllerErrorUsesErrorField() = runTest {
        tokens.token = Fixtures.TOKEN
        val error = assertFailsWith<ApiException> { api { json(Fixtures.NOT_FOUND, HttpStatusCode.NotFound) }.event(99) }
        assertEquals(ApiException.Kind.NotFound, error.kind)
        assertEquals("Evento non trovato", error.message)
        assertEquals("GET /api/v1/events/99", error.endpoint)
    }

    @Test
    fun forbiddenAndServerErrorsAreClassified() = runTest {
        tokens.token = Fixtures.TOKEN
        assertEquals(ApiException.Kind.Forbidden, assertFailsWith<ApiException> { api { json("{}", HttpStatusCode.Forbidden) }.events() }.kind)
        val server = assertFailsWith<ApiException> { api { respond("<html>boom</html>", HttpStatusCode.InternalServerError) }.events() }
        assertEquals(ApiException.Kind.Server, server.kind)
        assertEquals(500, server.status)
    }

    @Test
    fun malformedSuccessKeepsSerializationCause() = runTest {
        tokens.token = Fixtures.TOKEN
        // Shape the backend returned before the EventsController fix (a leaked transformer Item).
        val leaked = """{"${'$'}type":"item","transformerData":[{"id":"3"}],"maxDepth":1,"variant":"toObject"}"""
        val error = assertFailsWith<ApiException> { api { json(leaked, HttpStatusCode.Created) }.createEvent(CreateEventRequest("a", "b", "2026-01-01", "18:00", "c", 1, 0.0)) }
        assertEquals(ApiException.Kind.MalformedResponse, error.kind)
        assertIs<SerializationException>(error.cause)
        assertTrue(logs.any { it.startsWith("✗ POST /api/v1/events") })
    }

    @Test
    fun networkFailureIsNetworkKind() = runTest {
        val error = assertFailsWith<ApiException> { api { throw IOException("connection refused") }.providers() }
        assertEquals(ApiException.Kind.Network, error.kind)
    }

    @Test
    fun logoutClearsTokenEvenWhenServerRejects() = runTest {
        tokens.token = Fixtures.TOKEN
        assertFailsWith<ApiException> { api { json(Fixtures.UNAUTHORIZED, HttpStatusCode.Unauthorized) }.logout() }
        assertNull(tokens.token)
    }

    @Test
    fun logsRedactPasswordsTokensAndEmails() = runTest {
        api { json(Fixtures.AUTH_RESPONSE) }.login("andri@example.com", "secret-pass")
        val all = logs.joinToString("\n")
        assertFalse(all.contains("secret-pass"), all)
        assertFalse(all.contains(Fixtures.TOKEN), all)
        assertFalse(all.contains("andri@example.com"), all)
        assertTrue(all.contains("→ POST /api/v1/auth/login"))
        assertTrue(all.contains("← 200 POST /api/v1/auth/login"))
        assertTrue(all.contains("a***@example.com"))
    }
}
