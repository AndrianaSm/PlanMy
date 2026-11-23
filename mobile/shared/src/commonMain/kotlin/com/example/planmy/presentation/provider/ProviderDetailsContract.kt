package com.example.planmy.presentation.provider

import com.example.planmy.domain.model.Event
import com.example.planmy.presentation.common.UiText
import com.example.planmy.domain.model.Provider

data class ProviderDetailsState(
    val provider: Provider? = null,
    /** Events the provider can be booked for (not cancelled). */
    val events: List<Event> = emptyList(),
    val bookingEvent: Event? = null,
    val alreadyBooked: Boolean = false,
    val fitsGuests: Boolean = false,
    /** The user tapped Add Service and has to confirm before the booking is sent. */
    val isConfirmingBooking: Boolean = false,
    val isBooking: Boolean = false,
)

sealed interface ProviderDetailsEvent {
    data class EventSelected(val eventId: Long) : ProviderDetailsEvent
    data object AddService : ProviderDetailsEvent
    data object ConfirmBooking : ProviderDetailsEvent
    data object DismissBooking : ProviderDetailsEvent
    data object Contact : ProviderDetailsEvent
}

sealed interface ProviderDetailsEffect {
    data class ServiceAdded(val eventId: Long, val message: UiText) : ProviderDetailsEffect
    data class OpenConversation(val conversationId: Long) : ProviderDetailsEffect
    data class ShowMessage(val text: UiText) : ProviderDetailsEffect
}
