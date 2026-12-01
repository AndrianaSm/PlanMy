package com.example.planmy.domain

import com.example.planmy.domain.model.Booking
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.EventDraft
import com.example.planmy.domain.model.EventStatus
import com.example.planmy.domain.model.Provider
import com.example.planmy.domain.model.today
import com.example.planmy.domain.repository.EventRepository
import com.example.planmy.domain.session.PlanningSession
import com.example.planmy.domain.usecase.BookServiceUseCase
import com.example.planmy.domain.usecase.FilterProvidersUseCase
import com.example.planmy.domain.usecase.GetServiceCategoriesUseCase
import com.example.planmy.domain.usecase.ObserveActiveEventUseCase
import com.example.planmy.domain.usecase.ObserveProfileSummaryUseCase
import com.example.planmy.domain.usecase.SaveEventUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class FakeEventRepository(initial: List<Event> = emptyList()) : EventRepository {
    override val events = MutableStateFlow(initial)
    override val isLoading = MutableStateFlow(false)
    val booked = mutableListOf<Triple<Long, Long, Double>>()
    var bookedDate: LocalDate? = null

    override suspend fun refresh() = Unit
    override suspend fun refresh(id: Long) = events.value.first { it.id == id }
    override suspend fun create(draft: EventDraft) =
        event(id = 99, date = draft.date.toString()).copy(name = draft.name).also { events.value += it }
    override suspend fun update(id: Long, draft: EventDraft, status: EventStatus?) = refresh(id)
    override suspend fun delete(id: Long) { events.value = events.value.filterNot { it.id == id } }
    override suspend fun bookService(eventId: Long, providerId: Long, price: Double, serviceDate: LocalDate?) {
        booked += Triple(eventId, providerId, price)
        bookedDate = serviceDate
    }
    override fun clear() { events.value = emptyList() }
}

internal fun event(id: Long, date: String, status: EventStatus = EventStatus.PLANNING, bookings: List<Booking> = emptyList()) =
    Event(id = id, name = "Event $id", eventType = "Party", date = date, time = "18:00", location = "Brooklyn", guests = 40, budget = 5000.0, status = status, bookings = bookings)

internal fun provider(id: Long, category: String, price: Double? = 100.0, maxGuests: Int? = null) =
    Provider(id, "Provider $id", category, "Brooklyn", "Lovely $category", null, price, "PER_EVENT", 4.5, 10, maxGuests)

private fun booking(price: Double, paid: Double, status: String = "CONFIRMED") =
    Booking(1, 1, 1, "Venue", "VENUE", null, null, price, paid, status)

private val soon = today().plus(DatePeriod(days = 10)).toString()
private val later = today().plus(DatePeriod(days = 40)).toString()
private val past = today().plus(DatePeriod(days = -5)).toString()

class DomainUseCaseTest {

    @Test
    fun activeEventDefaultsToNextUpcomingAndFollowsSelection() = runTest {
        val repo = FakeEventRepository(listOf(event(1, later), event(2, past), event(3, soon)))
        val planning = PlanningSession()
        val observe = ObserveActiveEventUseCase(repo, planning)
        assertEquals(3L, observe().first()?.id)
        planning.select(1)
        assertEquals(1L, observe().first()?.id)
    }

    @Test
    fun saveEventValidatesAndSelectsTheNewEvent() = runTest {
        val repo = FakeEventRepository()
        val planning = PlanningSession()
        val save = SaveEventUseCase(repo, planning)
        val draft = EventDraft("Maya’s 30th", "Birthday", LocalDate(2026, 10, 24), LocalTime(18, 0), "Brooklyn", 40, 6000.0)

        assertFailsWith<IllegalArgumentException> { save(null, draft.copy(guests = 0)) }
        val created = save(null, draft)
        assertEquals(created.id, planning.activeEventId.value)
    }

    @Test
    fun categoriesComeFromTheProvidersAndFilterWithSearch() {
        val providers = listOf(provider(1, "VENUE"), provider(2, "CATERING"), provider(3, "PHOTOGRAPHY"), provider(4, "venue"))
        val categories = GetServiceCategoriesUseCase()(providers)
        assertEquals(listOf("All services", "Catering", "Photography", "Venue"), categories.map { it.label })

        val filter = FilterProvidersUseCase()
        assertEquals(listOf(1L, 4L), filter(providers, categories.last(), "").map { it.id })
        assertEquals(listOf(3L), filter(providers, categories.first(), "photo").map { it.id })
        assertEquals(4, filter(providers, null, " ").size)
    }

    @Test
    fun bookServiceUsesListedPriceAndEventDate() = runTest {
        val repo = FakeEventRepository()
        val book = BookServiceUseCase(repo)
        book(event(5, "2026-11-05"), provider(1, "VENUE", price = 1800.0))
        assertEquals(Triple(5L, 1L, 1800.0), repo.booked.single())
        assertEquals(LocalDate(2026, 11, 5), repo.bookedDate)
        assertFailsWith<IllegalArgumentException> { book(event(5, "2026-11-05"), provider(2, "VENUE", price = null)) }
    }

    @Test
    fun bookServiceMultipliesPerGuestPricesByTheGuestCount() = runTest {
        val repo = FakeEventRepository()
        val catering = provider(2, "CATERING", price = 30.0).copy(priceUnit = "PER_GUEST")
        BookServiceUseCase(repo)(event(5, "2026-11-05"), catering) // 40 guests
        assertEquals(Triple(5L, 2L, 1200.0), repo.booked.single())
    }

    @Test
    fun profileSummaryCountsUpcomingBookingsAndPayments() = runTest {
        val repo = FakeEventRepository(
            listOf(
                event(1, soon, bookings = listOf(booking(1800.0, 900.0), booking(650.0, 0.0, "PENDING"))),
                event(2, later, status = EventStatus.CANCELLED),
                event(3, past),
            ),
        )
        val summary = ObserveProfileSummaryUseCase(repo)().first()
        assertEquals(1, summary.upcomingEvents)
        assertEquals(2, summary.bookings)
        assertEquals(1, summary.confirmedBookings)
        assertEquals(1L, summary.nextEvent?.id)
    }
}
