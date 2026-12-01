package com.example.planmy.presentation.common.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Booking
import com.example.planmy.domain.model.ChatMessage
import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.ProfileSummary
import com.example.planmy.domain.model.Provider
import com.example.planmy.domain.model.ServiceCategory
import com.example.planmy.domain.model.User
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyTheme

/** Sample data for @Preview functions. */
object PreviewData {
    val user = User(6, "Andriana", "andri@example.com", "AN", null, null)

    val booking = Booking(1, 3, 1, "The Garden Loft", "VENUE", null, "2026-11-05", 1800.0, 0.0, "CONFIRMED")

    val event = Event(
        id = 3, name = "Maya’s 30th birthday", eventType = "Birthday", date = "2026-11-05", time = "18:00:00",
        location = "Brooklyn, NY", guests = 40, budget = 6000.0, bookedServicesCount = 1, bookings = listOf(booking),
    )

    val emptyEvent = event.copy(id = 4, name = "Baby shower", date = "2026-12-12", bookedServicesCount = 0, bookings = emptyList())

    val provider = Provider(
        1, "The Garden Loft", "VENUE", "Williamsburg, Brooklyn", "A light-filled loft with a private garden.",
        null, 1800.0, "PER_EVENT", 4.9, 128, 60,
    )

    val providers = listOf(
        provider,
        Provider(2, "Sage & Salt", "CATERING", "Brooklyn, NY", "Seasonal menus.", null, 30.0, "PER_GUEST", 4.8, 85, null),
    )

    val categories = listOf(ServiceCategory("All services", null), ServiceCategory("Catering", "CATERING"), ServiceCategory("Venue", "VENUE"))

    val conversation = Conversation(5, 3, event.name, 1, "The Garden Loft", null, "Your evening is confirmed ✨", "2026-11-22T10:24:00Z")
    val messages = listOf(
        ChatMessage("1", 5, "Your evening is confirmed ✨", fromUser = false, sentAt = "2026-11-22T10:24:00Z"),
        ChatMessage("2", 5, "Wonderful, thank you! Can we visit the garden next week?", fromUser = true, sentAt = "2026-11-22T10:30:00Z"),
        ChatMessage("3", 5, "Thanks for your message! We’ll get back to you as soon as possible.", fromUser = false, sentAt = "2026-11-22T10:30:02Z"),
    )

    val summary = ProfileSummary(upcomingEvents = 1, bookings = 1, confirmedBookings = 1, nextEvent = event)
}

/** Theme + cream background + padding for component previews. */
@Composable
fun PreviewSurface(content: @Composable ColumnScope.() -> Unit) {
    PlanMyTheme {
        Column(Modifier.background(PlanMyColors.Cream).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}
