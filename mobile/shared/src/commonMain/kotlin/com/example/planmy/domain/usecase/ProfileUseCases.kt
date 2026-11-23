package com.example.planmy.domain.usecase

import com.example.planmy.domain.model.ProfileSummary
import com.example.planmy.domain.model.bookingCount
import com.example.planmy.domain.model.isUpcoming
import com.example.planmy.domain.model.localDate
import com.example.planmy.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveProfileSummaryUseCase(private val events: EventRepository) {
    operator fun invoke(): Flow<ProfileSummary> = events.events.map { list ->
        val upcoming = list.filter { it.isUpcoming() }.sortedBy { it.localDate() }
        val bookings = list.flatMap { it.bookings }
        ProfileSummary(
            upcomingEvents = upcoming.size,
            bookings = list.sumOf { it.bookingCount },
            confirmedBookings = bookings.count { it.status.equals("CONFIRMED", ignoreCase = true) },
            nextEvent = upcoming.firstOrNull(),
        )
    }
}
