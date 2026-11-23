package com.example.planmy.data.network

import com.example.planmy.domain.model.EventStatus
import com.example.planmy.domain.model.User
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Pure (de)serialization of every DTO against bodies taken from the backend. */
class ApiContractTest {

    @Test
    fun loginRequestSerializesExactFields() {
        val json = ApiJson.encodeToString(LoginRequest("andri@example.com", "secret-pass"))
        assertEquals("""{"email":"andri@example.com","password":"secret-pass"}""", json)
    }

    @Test
    fun signupRequestUsesPasswordConfirmationKey() {
        val json = ApiJson.parseToJsonElement(ApiJson.encodeToString(SignupRequest("A", "a@example.com", "password1", "password1"))).jsonObject
        assertEquals(setOf("name", "email", "password", "passwordConfirmation"), json.keys)
    }

    @Test
    fun loginAndSignupResponseIsWrappedInData() {
        val response = ApiJson.decodeFromString<AuthResponse>(Fixtures.AUTH_RESPONSE)
        assertEquals(Fixtures.TOKEN, response.data.token)
        assertEquals(6L, response.data.user.id)
        assertEquals("AN", response.data.user.initials)
        assertEquals("2026-11-22T14:43:12.062+00:00", response.data.user.createdAt)
    }

    @Test
    fun authResponseWithoutEnvelopeIsRejected() {
        // The bug that started this audit: token/user are not at the root.
        assertFailsWith<SerializationException> { ApiJson.decodeFromString<AuthResponse>("""{"token":"x","user":{"id":"1","name":"a","email":"b"}}""") }
    }

    @Test
    fun profileResponseIsWrappedInData() {
        val user = ApiJson.decodeFromString<ProfileResponse>(Fixtures.PROFILE_RESPONSE).data.toDomain()
        assertEquals(User(6, "Andriana", "andri@example.com", "AN", "2026-11-22T14:43:12.062+00:00", "2026-11-22T14:43:12.062+00:00"), user)
    }

    @Test
    fun createEventRequestMatchesValidator() {
        val json = ApiJson.parseToJsonElement(
            ApiJson.encodeToString(CreateEventRequest("Maya’s 30th", "Birthday", "2026-10-24", "18:00", "Brooklyn", 40, 6000.0)),
        ).jsonObject
        assertEquals(setOf("name", "eventType", "date", "time", "location", "guests", "budget"), json.keys)
        assertEquals(40, json["guests"]!!.jsonPrimitive.int)
        assertFalse(json["guests"]!!.jsonPrimitive.isString, "guests must be a JSON number (vine.number)")
        assertFalse(json["budget"]!!.jsonPrimitive.isString, "budget must be a JSON number (vine.number)")
        assertEquals("2026-10-24", json["date"]!!.jsonPrimitive.content)
        assertEquals("18:00", json["time"]!!.jsonPrimitive.content)
    }

    @Test
    fun updateEventRequestOmitsUnsetFields() {
        val json = ApiJson.encodeToString(UpdateEventRequest(name = "New name", status = "CANCELLED"))
        assertEquals("""{"name":"New name","status":"CANCELLED"}""", json)
    }

    @Test
    fun createEventResponseHasNoStatusAndRawDecimals() {
        val dto = ApiJson.decodeFromString<EventResponse>(Fixtures.EVENT_CREATED)
        assertNull(dto.status)
        assertEquals(100.0, dto.budget)
        assertEquals("18:00", dto.time)
        val event = dto.toDomain()
        assertEquals(3L, event.id)
        assertEquals(6L, event.userId)
        assertEquals(EventStatus.PLANNING, event.status)
        assertTrue(event.bookings.isEmpty())
    }

    @Test
    fun eventListIsRootArrayWithBookedCount() {
        val events = ApiJson.decodeFromString<EventListResponse>(Fixtures.EVENT_LIST).map { it.toDomain() }
        assertEquals(listOf(2L, 3L), events.map { it.id })
        assertEquals(100.0, events[0].budget)
        assertEquals("12:22:00", events[0].time)
        assertEquals(EventStatus.CONFIRMED, events[1].status)
        assertEquals(1, events[1].bookedServicesCount)
    }

    @Test
    fun eventDetailIncludesBookings() {
        val event = ApiJson.decodeFromString<EventDetailResponse>(Fixtures.EVENT_DETAIL).toDomain()
        val booking = event.bookings.single()
        assertEquals(1L, booking.providerId)
        assertEquals(3L, booking.eventId)
        assertEquals(1800.0, booking.price)
        assertEquals(0.0, booking.paidAmount)
        assertEquals(1, event.bookedServicesCount)
    }

    @Test
    fun createBookingResponseIsNotABookingTransformer() {
        val dto = ApiJson.decodeFromString<CreateBookingResponse>(Fixtures.BOOKING_CREATED)
        assertEquals(3L, dto.eventId)
        assertEquals(1800.0, dto.price)
        // The old app decoded this as the detail Booking, which requires providerName.
        assertFailsWith<SerializationException> { ApiJson.decodeFromString<EventBookingResponse>(Fixtures.BOOKING_CREATED) }
    }

    @Test
    fun createBookingRequestSendsNumericProviderId() {
        assertEquals("""{"providerId":1,"serviceDate":"2026-11-05","price":1800.0}""", ApiJson.encodeToString(CreateBookingRequest(1, "2026-11-05", 1800.0)))
        assertEquals("""{"providerId":1,"price":30.0}""", ApiJson.encodeToString(CreateBookingRequest(1, null, 30.0)))
    }

    @Test
    fun providerListDecodesStringDecimalsAndNulls() {
        val providers = ApiJson.decodeFromString<List<ProviderResponse>>(Fixtures.PROVIDERS).map { it.toDomain() }
        assertEquals(4.9, providers[0].rating)
        assertEquals(1800.0, providers[0].price)
        assertEquals(80, providers[0].maxGuests)
        assertNull(providers[1].rating)
        assertNull(providers[1].maxGuests)
        assertNull(providers[1].description)
    }

    @Test
    fun conversationsAllowNullLastMessage() {
        val conversations = ApiJson.decodeFromString<List<ConversationResponse>>(Fixtures.CONVERSATIONS).map { it.toDomain() }
        assertEquals("2026-11-22T15:10:00.000Z", conversations[0].lastMessageAt)
        assertNull(conversations[1].lastMessage)
        assertEquals(2L, conversations[1].providerId)
    }

    @Test
    fun idsAcceptBothStringAndNumber() {
        assertEquals(7L, ApiJson.decodeFromString<UserResponse>("""{"id":7,"name":"a","email":"b"}""").id)
        assertFailsWith<SerializationException> { ApiJson.decodeFromString<UserResponse>("""{"id":"abc","name":"a","email":"b"}""") }
    }

    @Test
    fun unknownFieldsAreIgnored() {
        val element = ApiJson.parseToJsonElement(Fixtures.EVENT_CREATED).jsonObject
        val withExtra = JsonObject(element + ("somethingNew" to ApiJson.parseToJsonElement("true")))
        assertEquals(3L, ApiJson.decodeFromString<EventResponse>(withExtra.toString()).id)
    }
}
