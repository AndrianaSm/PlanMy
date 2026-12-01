package com.example.planmy.presentation.events

import com.example.planmy.domain.model.Event
import com.example.planmy.presentation.common.UiText

data class MyEventsState(
    val events: List<Event> = emptyList(),
    /** The event list is still loading. */
    val isLoading: Boolean = false,
)

data class EventDetailsState(
    val event: Event? = null,
    val bookedTotal: Double = 0.0,
    val budgetLeft: Double = 0.0,
)

sealed interface EventDetailsEvent {
    data object AddServices : EventDetailsEvent
}

sealed interface EventDetailsEffect {
    data object OpenExplore : EventDetailsEffect
    data class ShowMessage(val text: UiText) : EventDetailsEffect
}
