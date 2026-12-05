package com.example.planmy.data.repository

import com.example.planmy.data.network.CreateBookingRequest
import com.example.planmy.data.network.CreateEventRequest
import com.example.planmy.data.network.PlanMyApi
import com.example.planmy.data.network.UpdateEventRequest
import com.example.planmy.domain.model.ApiException
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.EventDraft
import com.example.planmy.domain.model.EventStatus
import com.example.planmy.domain.repository.EventRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class EventRepositoryImpl(private val api: PlanMyApi) : EventRepository {
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    override val events: StateFlow<List<Event>> = _events.asStateFlow()
    private val loading = LoadingCounter()
    override val isLoading: Flow<Boolean> = loading.isLoading

    override suspend fun refresh() = loading.track {
        val list = api.events()
        // Bookings only come with GET /events/:id; load them so totals and thumbnails are available.
        val detailed = coroutineScope {
            list.map { event ->
                async {
                    try {
                        api.event(event.id)
                    } catch (e: ApiException) {
                        event
                    }
                }
            }.awaitAll()
        }
        _events.value = detailed
    }

    override suspend fun refresh(id: Long): Event = api.event(id).also(::upsert)

    override suspend fun create(draft: EventDraft): Event = api.createEvent(draft.toCreateRequest()).also(::upsert)

    override suspend fun update(id: Long, draft: EventDraft, status: EventStatus?): Event {
        api.updateEvent(id, draft.toUpdateRequest(status))
        return refresh(id)
    }

    override suspend fun delete(id: Long) {
        api.deleteEvent(id)
        _events.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun bookService(eventId: Long, providerId: Long, price: Double, serviceDate: LocalDate?) {
        api.createBooking(eventId, CreateBookingRequest(providerId, serviceDate?.toString(), price))
        refresh(eventId)
    }

    override fun clear() {
        _events.value = emptyList()
    }

    private fun upsert(event: Event) = _events.update { list ->
        if (list.any { it.id == event.id }) list.map { if (it.id == event.id) event else it } else list + event
    }
}

private fun LocalTime.apiTime() = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

private fun EventDraft.toCreateRequest() =
    CreateEventRequest(name, eventType, date.toString(), time.apiTime(), location, guests, budget)

private fun EventDraft.toUpdateRequest(status: EventStatus?) =
    UpdateEventRequest(name, eventType, date.toString(), time.apiTime(), location, guests, budget, status?.name)
