package com.example.planmy.data.network

import com.example.planmy.domain.model.Booking
import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.EventStatus
import com.example.planmy.domain.model.Provider
import com.example.planmy.domain.model.Session
import com.example.planmy.domain.model.User
fun UserResponse.toDomain() = User(id, name, email, initials, createdAt, updatedAt)

fun AuthPayload.toDomain() = Session(user.toDomain(), token)

fun EventResponse.toDomain() = Event(
    id = id, userId = userId, name = name, eventType = eventType, date = date, time = time,
    location = location, guests = guests, budget = budget, status = EventStatus.fromApi(status), createdAt = createdAt,
)

fun EventListItemResponse.toDomain() = Event(
    id = id, userId = userId, name = name, eventType = eventType, date = date, time = time,
    location = location, guests = guests, budget = budget, status = EventStatus.fromApi(status), createdAt = createdAt,
    bookedServicesCount = bookedServicesCount,
)

fun EventDetailResponse.toDomain() = Event(
    id = id, userId = userId, name = name, eventType = eventType, date = date, time = time,
    location = location, guests = guests, budget = budget, status = EventStatus.fromApi(status), createdAt = createdAt,
    bookedServicesCount = bookings.count { it.status.equals("CONFIRMED", ignoreCase = true) },
    bookings = bookings.map { it.toDomain(eventId = id) },
)

fun EventBookingResponse.toDomain(eventId: Long) = Booking(
    id = id, eventId = eventId, providerId = providerId, providerName = providerName, category = category,
    imageUrl = ProviderImages.resolve(imageUrl, category, providerId), serviceDate = serviceDate, price = price, paidAmount = paidAmount ?: 0.0, status = status,
)

fun ProviderResponse.toDomain() = Provider(
    id = id, name = name, category = category, location = location, description = description, imageUrl = ProviderImages.resolve(imageUrl, category, id),
    price = price, priceUnit = priceUnit, rating = rating, reviewCount = reviewCount, maxGuests = maxGuests,
)

fun ConversationResponse.toDomain() = Conversation(
    id = id, eventId = eventId, eventName = eventName, providerId = providerId, providerName = providerName,
    providerImageUrl = ProviderImages.resolve(providerImageUrl, category = null, providerId = providerId), lastMessage = lastMessage, lastMessageAt = lastMessageAt,
)
