package com.example.planmy.domain.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The event the user chose to plan for; drives Explore and "Booking for". Null means "next upcoming". */
class PlanningSession {
    private val _activeEventId = MutableStateFlow<Long?>(null)
    val activeEventId: StateFlow<Long?> = _activeEventId.asStateFlow()

    fun select(eventId: Long?) {
        _activeEventId.value = eventId
    }
}
