package com.example.planmy.domain.model

/*
 * Domain models used by the UI. They are not serialized directly; ApiMappers.kt builds
 * them from the wire DTOs in ApiDtos.kt, so backend quirks (string ids, decimal strings,
 * missing status on create) are handled in one place.
 */

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val initials: String?,
    val createdAt: String?,
    val updatedAt: String?,
)

data class Event(
    val id: Long,
    val userId: Long? = null,
    val name: String,
    val eventType: String,
    /** `YYYY-MM-DD`. */
    val date: String,
    /** `HH:mm` or `HH:mm:ss`. */
    val time: String,
    val location: String,
    val guests: Int,
    val budget: Double,
    val status: EventStatus = EventStatus.PLANNING,
    val createdAt: String? = null,
    /** Confirmed bookings: from the list endpoint, or counted from the detail endpoint's bookings. */
    val bookedServicesCount: Int = 0,
    /** Only filled by the detail endpoint. */
    val bookings: List<Booking> = emptyList(),
)

enum class EventStatus {
    PLANNING, CONFIRMED, CANCELLED;

    companion object {
        /** Unknown or missing values (POST /events omits status) fall back to PLANNING, the DB default. */
        fun fromApi(value: String?): EventStatus = entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PLANNING
    }
}

data class Provider(
    val id: Long,
    val name: String,
    val category: String,
    val location: String?,
    val description: String?,
    val imageUrl: String?,
    val price: Double?,
    val priceUnit: String?,
    val rating: Double?,
    val reviewCount: Int?,
    val maxGuests: Int?,
)

data class Booking(
    val id: Long,
    val eventId: Long?,
    val providerId: Long,
    val providerName: String,
    val category: String?,
    val imageUrl: String?,
    val serviceDate: String?,
    val price: Double,
    val paidAmount: Double,
    val status: String,
)

data class Conversation(
    val id: Long,
    val eventId: Long,
    val eventName: String,
    val providerId: Long,
    val providerName: String,
    val providerImageUrl: String?,
    val lastMessage: String?,
    val lastMessageAt: String?,
)

/** Result of POST /api/v1/auth/login and /signup. */
data class Session(val user: User, val token: String)
