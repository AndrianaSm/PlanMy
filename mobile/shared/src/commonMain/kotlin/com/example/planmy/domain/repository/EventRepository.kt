package com.example.planmy.domain.repository

import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.EventDraft
import com.example.planmy.domain.model.EventStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDate

interface EventRepository {
    /** The signed-in user's events, including bookings once their details are loaded. */
    val events: StateFlow<List<Event>>

    /** True while the event list is being loaded. */
    val isLoading: Flow<Boolean>

    suspend fun refresh()
    suspend fun refresh(id: Long): Event
    suspend fun create(draft: EventDraft): Event
    suspend fun update(id: Long, draft: EventDraft, status: EventStatus? = null): Event
    suspend fun delete(id: Long)
    suspend fun bookService(eventId: Long, providerId: Long, price: Double, serviceDate: LocalDate?)
    fun clear()
}
