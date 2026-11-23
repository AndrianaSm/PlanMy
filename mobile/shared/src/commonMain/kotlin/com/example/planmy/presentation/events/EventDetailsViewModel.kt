package com.example.planmy.presentation.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planmy.core.mvi.setEffect
import com.example.planmy.domain.model.bookedTotal
import com.example.planmy.domain.model.budgetLeft
import com.example.planmy.domain.usecase.ObserveEventUseCase
import com.example.planmy.domain.usecase.RefreshEventUseCase
import com.example.planmy.domain.usecase.SelectActiveEventUseCase
import com.example.planmy.presentation.common.userMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EventDetailsViewModel(
    private val eventId: Long,
    observeEvent: ObserveEventUseCase,
    refreshEvent: RefreshEventUseCase,
    private val selectActiveEvent: SelectActiveEventUseCase,
) : ViewModel() {
    private val _effects = Channel<EventDetailsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val state: StateFlow<EventDetailsState> = observeEvent(eventId).map { event ->
        if (event == null) EventDetailsState()
        else EventDetailsState(event = event, bookedTotal = event.bookedTotal, budgetLeft = event.budgetLeft)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EventDetailsState())

    init {
        viewModelScope.launch {
            try {
                refreshEvent(eventId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _effects.setEffect(EventDetailsEffect.ShowMessage(e.userMessage()))
            }
        }
    }

    fun onEvent(event: EventDetailsEvent) {
        when (event) {
            EventDetailsEvent.AddServices -> {
                selectActiveEvent(eventId)
                _effects.setEffect(EventDetailsEffect.OpenExplore)
            }
        }
    }
}
