package com.example.planmy.domain.usecase

import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.EventDraft
import com.example.planmy.domain.model.localDate
import com.example.planmy.domain.model.nextUpcoming
import com.example.planmy.domain.repository.EventRepository
import com.example.planmy.domain.session.PlanningSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class ObserveEventsUseCase(private val events: EventRepository) {
    operator fun invoke(): Flow<List<Event>> = events.events.map { list -> list.sortedBy { it.localDate() } }
}

class ObserveEventsLoadingUseCase(private val events: EventRepository) {
    operator fun invoke(): Flow<Boolean> = events.isLoading
}

class ObserveEventUseCase(private val events: EventRepository) {
    operator fun invoke(id: Long): Flow<Event?> = events.events.map { list -> list.firstOrNull { it.id == id } }
}

class RefreshEventsUseCase(private val events: EventRepository) {
    suspend operator fun invoke() = events.refresh()
}

class RefreshEventUseCase(private val events: EventRepository) {
    suspend operator fun invoke(id: Long): Event = events.refresh(id)
}

/** Creates the event, or updates [eventId], and makes it the event being planned. */
class SaveEventUseCase(private val events: EventRepository, private val planning: PlanningSession) {
    suspend operator fun invoke(eventId: Long?, draft: EventDraft): Event {
        require(draft.name.isNotBlank() && draft.location.isNotBlank()) { "Name and location are required." }
        require(draft.guests > 0) { "Add at least one guest." }
        require(draft.budget >= 0) { "The budget can’t be negative." }
        val event = if (eventId == null) events.create(draft) else events.update(eventId, draft)
        planning.select(event.id)
        return event
    }
}

class DeleteEventUseCase(private val events: EventRepository, private val planning: PlanningSession) {
    suspend operator fun invoke(id: Long) {
        events.delete(id)
        if (planning.activeEventId.value == id) planning.select(null)
    }
}

/** The event chosen in [PlanningSession], or the next upcoming one. */
class ObserveActiveEventUseCase(private val events: EventRepository, private val planning: PlanningSession) {
    operator fun invoke(): Flow<Event?> = combine(events.events, planning.activeEventId) { list, id ->
        id?.let { selected -> list.firstOrNull { it.id == selected } } ?: list.nextUpcoming()
    }
}

class SelectActiveEventUseCase(private val planning: PlanningSession) {
    operator fun invoke(eventId: Long) = planning.select(eventId)
}
