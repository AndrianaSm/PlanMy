package com.example.planmy.presentation.provider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planmy.core.mvi.setEffect
import com.example.planmy.domain.model.EventStatus
import com.example.planmy.domain.model.fits
import com.example.planmy.domain.model.hasBooked
import com.example.planmy.domain.usecase.BookServiceUseCase
import com.example.planmy.domain.usecase.FindConversationUseCase
import com.example.planmy.domain.usecase.GetProviderUseCase
import com.example.planmy.domain.usecase.ObserveActiveEventUseCase
import com.example.planmy.domain.usecase.ObserveEventsUseCase
import com.example.planmy.domain.usecase.ObserveProvidersUseCase
import com.example.planmy.domain.usecase.RefreshConversationsUseCase
import com.example.planmy.domain.usecase.SelectActiveEventUseCase
import com.example.planmy.presentation.common.UiText
import com.example.planmy.presentation.common.userMessage
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.provider_booking_success
import planmy.shared.generated.resources.provider_no_conversation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProviderDetailsViewModel(
    private val providerId: Long,
    observeProviders: ObserveProvidersUseCase,
    observeEvents: ObserveEventsUseCase,
    observeActiveEvent: ObserveActiveEventUseCase,
    private val getProvider: GetProviderUseCase,
    private val selectActiveEvent: SelectActiveEventUseCase,
    private val bookService: BookServiceUseCase,
    private val findConversation: FindConversationUseCase,
    private val refreshConversations: RefreshConversationsUseCase,
) : ViewModel() {
    private val booking = MutableStateFlow(BookingStep.None)
    private val _effects = Channel<ProviderDetailsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val state: StateFlow<ProviderDetailsState> = combine(
        observeProviders().map { list -> list.firstOrNull { it.id == providerId } },
        observeEvents(),
        observeActiveEvent(),
        booking,
    ) { provider, events, active, step ->
        val bookable = events.filter { it.status != EventStatus.CANCELLED }
        val bookingEvent = active?.takeIf { it.status != EventStatus.CANCELLED } ?: bookable.firstOrNull()
        ProviderDetailsState(
            provider = provider,
            events = bookable,
            bookingEvent = bookingEvent,
            alreadyBooked = provider != null && bookingEvent?.hasBooked(provider.id) == true,
            fitsGuests = provider != null && bookingEvent != null && provider.fits(bookingEvent.guests),
            isConfirmingBooking = step == BookingStep.Confirming,
            isBooking = step == BookingStep.Sending,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProviderDetailsState())

    init {
        viewModelScope.launch { runCatching { getProvider(providerId) } }
    }

    fun onEvent(event: ProviderDetailsEvent) {
        when (event) {
            is ProviderDetailsEvent.EventSelected -> selectActiveEvent(event.eventId)
            ProviderDetailsEvent.AddService -> if (booking.value == BookingStep.None) booking.value = BookingStep.Confirming
            ProviderDetailsEvent.DismissBooking -> if (booking.value == BookingStep.Confirming) booking.value = BookingStep.None
            ProviderDetailsEvent.ConfirmBooking -> confirmBooking()
            ProviderDetailsEvent.Contact -> contact()
        }
    }

    /** Sends POST /events/:id/bookings; a success response means the booking is stored. */
    private fun confirmBooking() {
        val current = state.value
        val provider = current.provider ?: return
        val event = current.bookingEvent ?: return
        if (booking.value != BookingStep.Confirming) return
        booking.value = BookingStep.Sending
        viewModelScope.launch {
            try {
                bookService(event, provider)
                runCatching { refreshConversations() }
                _effects.setEffect(ProviderDetailsEffect.ServiceAdded(event.id, UiText.Resource(Res.string.provider_booking_success, provider.name, event.name)))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _effects.setEffect(ProviderDetailsEffect.ShowMessage(e.userMessage()))
            } finally {
                booking.value = BookingStep.None
            }
        }
    }

    private fun contact() {
        val conversation = findConversation(providerId, state.value.bookingEvent?.id)
        _effects.setEffect(
            if (conversation != null) ProviderDetailsEffect.OpenConversation(conversation.id)
            else ProviderDetailsEffect.ShowMessage(UiText.Resource(Res.string.provider_no_conversation)),
        )
    }
}

private enum class BookingStep { None, Confirming, Sending }
