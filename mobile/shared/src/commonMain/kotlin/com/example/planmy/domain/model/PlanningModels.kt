package com.example.planmy.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** What the user fills in to create or edit an event. */
data class EventDraft(
    val name: String,
    val eventType: String,
    val date: LocalDate,
    val time: LocalTime,
    val location: String,
    val guests: Int,
    val budget: Double,
)

/** An Explore filter over the providers' categories as stored by the backend; [value] null means all. */
data class ServiceCategory(val label: String, val value: String?) {
    fun matches(provider: Provider): Boolean = value == null || provider.category.equals(value, ignoreCase = true)
}

data class ProfileSummary(
    val upcomingEvents: Int,
    val bookings: Int,
    val confirmedBookings: Int,
    val nextEvent: Event?,
)
