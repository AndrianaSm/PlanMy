package com.example.planmy.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
fun today(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

fun Event.localDate(): LocalDate? = runCatching { LocalDate.parse(date.take(10)) }.getOrNull()

fun Event.isUpcoming(today: LocalDate = today()): Boolean =
    status != EventStatus.CANCELLED && (localDate()?.let { it >= today } ?: false)

val Event.bookedTotal: Double get() = bookings.sumOf { it.price }
val Event.budgetLeft: Double get() = budget - bookedTotal

/** Bookings come only with the detail endpoint; fall back to the list endpoint's confirmed count. */
val Event.bookingCount: Int get() = bookings.size.takeIf { it > 0 } ?: bookedServicesCount

fun Event.hasBooked(providerId: Long): Boolean = bookings.any { it.providerId == providerId }

fun Provider.fits(guests: Int): Boolean = maxGuests == null || maxGuests >= guests

/**
 * What booking this provider costs for an event of [guests] people: per-guest prices are multiplied
 * by the guest count, other units (per event, per hour) are booked at the listed price.
 * Null when the provider only gives prices on request.
 */
fun Provider.bookingTotal(guests: Int): Double? = price?.let { if (priceUnit.equals("PER_GUEST", ignoreCase = true)) it * guests else it }

/** The event the user is most likely planning: the next upcoming one, else the first. */
fun List<Event>.nextUpcoming(): Event? =
    filter { it.isUpcoming() }.minByOrNull { it.localDate()!! } ?: firstOrNull()
