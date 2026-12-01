package com.example.planmy.presentation

import com.example.planmy.domain.FakeEventRepository
import com.example.planmy.domain.event
import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.model.Provider
import com.example.planmy.domain.provider
import com.example.planmy.domain.repository.ConversationRepository
import com.example.planmy.domain.repository.ProviderRepository
import com.example.planmy.domain.session.PlanningSession
import com.example.planmy.domain.usecase.BookServiceUseCase
import com.example.planmy.domain.usecase.FindConversationUseCase
import com.example.planmy.domain.usecase.GetProviderUseCase
import com.example.planmy.domain.usecase.ObserveActiveEventUseCase
import com.example.planmy.domain.usecase.ObserveEventsUseCase
import com.example.planmy.domain.usecase.ObserveProvidersUseCase
import com.example.planmy.domain.usecase.RefreshConversationsUseCase
import com.example.planmy.domain.usecase.SelectActiveEventUseCase
import com.example.planmy.presentation.provider.ProviderDetailsEffect
import com.example.planmy.presentation.provider.ProviderDetailsEvent
import com.example.planmy.presentation.provider.ProviderDetailsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private class FakeProviderRepository(list: List<Provider>) : ProviderRepository {
    override val providers = MutableStateFlow(list)
    override val isLoading = MutableStateFlow(false)
    override suspend fun refresh() = Unit
    override suspend fun provider(id: Long) = providers.value.first { it.id == id }
}

private class FakeConversationRepository : ConversationRepository {
    override val conversations = MutableStateFlow<List<Conversation>>(emptyList())
    override val isLoading = MutableStateFlow(false)
    override suspend fun refresh() = Unit
    override fun clear() = Unit
}

/** Booking is the MVP's "payment": nothing is sent until the user confirms, and success means it's stored. */
@OptIn(ExperimentalCoroutinesApi::class)
class ProviderBookingViewModelTest {
    private val events = FakeEventRepository(listOf(event(5, "2030-11-05")))
    private val providers = FakeProviderRepository(listOf(provider(1, "VENUE", price = 1800.0)))

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(): ProviderDetailsViewModel {
        val planning = PlanningSession()
        val conversations = FakeConversationRepository()
        return ProviderDetailsViewModel(
            providerId = 1,
            observeProviders = ObserveProvidersUseCase(providers),
            observeEvents = ObserveEventsUseCase(events),
            observeActiveEvent = ObserveActiveEventUseCase(events, planning),
            getProvider = GetProviderUseCase(providers),
            selectActiveEvent = SelectActiveEventUseCase(planning),
            bookService = BookServiceUseCase(events),
            findConversation = FindConversationUseCase(conversations),
            refreshConversations = RefreshConversationsUseCase(conversations),
        )
    }

    @Test
    fun bookingIsOnlySentAfterConfirmation() = runTest {
        val vm = viewModel()
        val effects = mutableListOf<ProviderDetailsEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effects.collect { effects += it } }

        vm.onEvent(ProviderDetailsEvent.AddService)
        assertTrue(vm.state.first().isConfirmingBooking)
        assertTrue(events.booked.isEmpty())

        vm.onEvent(ProviderDetailsEvent.ConfirmBooking)
        assertEquals(Triple(5L, 1L, 1800.0), events.booked.single())
        assertIs<ProviderDetailsEffect.ServiceAdded>(effects.single())
    }

    @Test
    fun dismissingSendsNothing() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        vm.onEvent(ProviderDetailsEvent.AddService)
        vm.onEvent(ProviderDetailsEvent.DismissBooking)
        assertEquals(false, vm.state.first().isConfirmingBooking)
        assertTrue(events.booked.isEmpty())
    }
}
