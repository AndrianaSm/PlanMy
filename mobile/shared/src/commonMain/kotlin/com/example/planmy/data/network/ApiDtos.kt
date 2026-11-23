package com.example.planmy.data.network

import kotlinx.serialization.Serializable

/*
 * Wire contracts for the AdonisJS API (backend/adonis/planmy-api), traced from
 * start/routes.ts → controllers → transformers/models. These are the source of truth for
 * (de)serialization; the UI uses the domain models in Models.kt, built by ApiMappers.kt.
 *
 * Envelopes: only controllers that call `serialize(...)` wrap their payload in
 * `{"data": ...}` — signup, login and profile. Every other endpoint uses `response.json(...)`
 * and returns the object or array at the root.
 */

/** `{"data": ...}` produced by Adonis `serialize()`. */
@Serializable
data class DataEnvelope<T>(val data: T)

// ---------- Auth & account ----------

/** POST /api/v1/auth/login — `loginValidator`. */
@Serializable
data class LoginRequest(val email: String, val password: String)

/** POST /api/v1/auth/signup — `signupValidator` (password 8–32 chars, must equal passwordConfirmation). */
@Serializable
data class SignupRequest(
    val name: String,
    val email: String,
    val password: String,
    val passwordConfirmation: String,
)

/** `data` of the login and signup responses. */
@Serializable
data class AuthPayload(val user: UserResponse, val token: String)

/** Login/signup response: `{"data": {"user": {...}, "token": "oat_..."}}`. */
typealias AuthResponse = DataEnvelope<AuthPayload>

/** `UserTransformer`: picks id, name, email, createdAt, updatedAt, initials. */
@Serializable
data class UserResponse(
    @Serializable(with = BigIntIdSerializer::class) val id: Long,
    val name: String,
    val email: String,
    /** ISO-8601 with offset, e.g. `2026-11-22T14:43:12.062+00:00`. */
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val initials: String? = null,
)

/** GET /api/v1/account/profile: `{"data": {user}}`. */
typealias ProfileResponse = DataEnvelope<UserResponse>

/** POST /api/v1/account/logout: `{"message": "Logged out successfully"}` (no envelope). */
@Serializable
data class LogoutResponse(val message: String? = null)

// ---------- Events ----------

/**
 * POST /api/v1/events — `createEventValidator`, plus the controller's own check:
 * `date` must parse with Luxon `DateTime.fromISO` (send `YYYY-MM-DD`) and `time` must match
 * `HH:mm` or `HH:mm:ss` (24h). `guests` is an integer ≥ 1, `budget` a number ≥ 0.
 * `eventType` is free text (the app sends Birthday, Wedding, …).
 */
@Serializable
data class CreateEventRequest(
    val name: String,
    val eventType: String,
    val date: String,
    val time: String,
    val location: String,
    val guests: Int,
    val budget: Double,
)

/** PUT /api/v1/events/:id — every field optional; null fields are omitted (see [ApiJson]). */
@Serializable
data class UpdateEventRequest(
    val name: String? = null,
    val eventType: String? = null,
    val date: String? = null,
    val time: String? = null,
    val location: String? = null,
    val guests: Int? = null,
    val budget: Double? = null,
    /** One of PLANNING, CONFIRMED, CANCELLED. */
    val status: String? = null,
)

/**
 * `EventTransformer.toObject()` — returned at the root by POST /events (201) and
 * PUT /events/:id (200).
 *
 * On creation the row is not re-read, so `status` (a DB default) is absent and `time` /
 * `budget` echo the request (`"18:00"`, `"6000"`), whereas reads return `"18:00:00"` and
 * `"6000.00"`.
 */
@Serializable
data class EventResponse(
    @Serializable(with = BigIntIdSerializer::class) val id: Long,
    @Serializable(with = BigIntIdSerializer::class) val userId: Long? = null,
    val name: String,
    val eventType: String,
    /** `YYYY-MM-DD`. */
    val date: String,
    /** `HH:mm` or `HH:mm:ss`. */
    val time: String,
    val location: String,
    val guests: Int,
    @Serializable(with = DecimalStringSerializer::class) val budget: Double,
    val status: String? = null,
    val createdAt: String? = null,
)

/** Element of GET /api/v1/events (a root JSON array): the event plus its confirmed-booking count. */
@Serializable
data class EventListItemResponse(
    @Serializable(with = BigIntIdSerializer::class) val id: Long,
    @Serializable(with = BigIntIdSerializer::class) val userId: Long? = null,
    val name: String,
    val eventType: String,
    val date: String,
    val time: String,
    val location: String,
    val guests: Int,
    @Serializable(with = DecimalStringSerializer::class) val budget: Double,
    val status: String? = null,
    val createdAt: String? = null,
    val bookedServicesCount: Int = 0,
)

/** GET /api/v1/events — `[EventListItemResponse, ...]` at the root (no envelope, no pagination). */
typealias EventListResponse = List<EventListItemResponse>

/** GET /api/v1/events/:id — the event plus its bookings (`BookingTransformer`). */
@Serializable
data class EventDetailResponse(
    @Serializable(with = BigIntIdSerializer::class) val id: Long,
    @Serializable(with = BigIntIdSerializer::class) val userId: Long? = null,
    val name: String,
    val eventType: String,
    val date: String,
    val time: String,
    val location: String,
    val guests: Int,
    @Serializable(with = DecimalStringSerializer::class) val budget: Double,
    val status: String? = null,
    val createdAt: String? = null,
    val bookings: List<EventBookingResponse> = emptyList(),
)

/** `BookingTransformer` — used inside GET /events/:id. Has no eventId/createdAt. */
@Serializable
data class EventBookingResponse(
    @Serializable(with = BigIntIdSerializer::class) val id: Long,
    @Serializable(with = BigIntIdSerializer::class) val providerId: Long,
    val providerName: String,
    val category: String? = null,
    val imageUrl: String? = null,
    /** `YYYY-MM-DD`. */
    val serviceDate: String? = null,
    @Serializable(with = DecimalStringSerializer::class) val price: Double,
    @Serializable(with = DecimalStringSerializer::class) val paidAmount: Double? = null,
    val status: String,
)

// ---------- Bookings ----------

/**
 * POST /api/v1/events/:id/bookings — validated by hand in BookingsController:
 * `providerId` positive integer, `price` number ≥ 0, optional ISO `serviceDate`.
 */
@Serializable
data class CreateBookingRequest(
    @Serializable(with = BigIntIdSerializer::class) val providerId: Long,
    val serviceDate: String? = null,
    val price: Double,
)

/** 201 body of POST /events/:id/bookings — built inline by the controller, not by BookingTransformer. */
@Serializable
data class CreateBookingResponse(
    @Serializable(with = BigIntIdSerializer::class) val id: Long,
    @Serializable(with = BigIntIdSerializer::class) val eventId: Long,
    @Serializable(with = BigIntIdSerializer::class) val providerId: Long,
    val serviceDate: String? = null,
    @Serializable(with = DecimalStringSerializer::class) val price: Double,
    val status: String,
    val createdAt: String? = null,
)

// ---------- Providers ----------

/**
 * GET /api/v1/providers (root array) and GET /api/v1/providers/:id — the Lucid model's
 * default serialization (camelCase columns). Public: no auth required.
 * `priceUnit` values seen: PER_EVENT, PER_GUEST.
 */
@Serializable
data class ProviderResponse(
    @Serializable(with = BigIntIdSerializer::class) val id: Long,
    val name: String,
    val category: String,
    val location: String? = null,
    val description: String? = null,
    val imageUrl: String? = null,
    @Serializable(with = DecimalStringSerializer::class) val price: Double? = null,
    val priceUnit: String? = null,
    @Serializable(with = DecimalStringSerializer::class) val rating: Double? = null,
    val reviewCount: Int? = null,
    val maxGuests: Int? = null,
)

// ---------- Conversations ----------

/** Row of the raw SQL in ConversationsController.index (root array). */
@Serializable
data class ConversationResponse(
    @Serializable(with = BigIntIdSerializer::class) val id: Long,
    @Serializable(with = BigIntIdSerializer::class) val eventId: Long,
    val eventName: String,
    @Serializable(with = BigIntIdSerializer::class) val providerId: Long,
    val providerName: String,
    val providerImageUrl: String? = null,
    val lastMessage: String? = null,
    /** ISO-8601 UTC timestamp (`...Z`) from node-postgres, or null when there are no messages. */
    val lastMessageAt: String? = null,
)
