package com.example.planmy.presentation.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planmy.core.mvi.setEffect
import com.example.planmy.core.mvi.setState
import com.example.planmy.domain.model.EventDraft
import com.example.planmy.domain.model.localDate
import com.example.planmy.domain.usecase.DeleteEventUseCase
import com.example.planmy.domain.usecase.ObserveEventUseCase
import com.example.planmy.domain.usecase.SaveEventUseCase
import com.example.planmy.presentation.common.parseTime
import com.example.planmy.presentation.common.userMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Creates a new event when [eventId] is null (Home tab), otherwise edits that event. */
class PlanEventViewModel(
    private val eventId: Long?,
    observeEvent: ObserveEventUseCase,
    private val saveEvent: SaveEventUseCase,
    private val deleteEvent: DeleteEventUseCase,
) : ViewModel() {
    private val emptyForm = PlanEventState()
    private val _state = MutableStateFlow(emptyForm.copy(isEditing = eventId != null))
    val state = _state.asStateFlow()
    private val _effects = Channel<PlanEventEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        if (eventId != null) viewModelScope.launch {
            val event = observeEvent(eventId).filterNotNull().first()
            _state.setState {
                it.copy(
                    originalName = event.name,
                    eventType = event.eventType,
                    date = event.localDate(),
                    time = parseTime(event.time) ?: it.time,
                    location = event.location,
                    guests = event.guests.toString(),
                    budget = event.budget.toLong().toString(),
                    name = event.name,
                )
            }
        }
    }

    fun onEvent(event: PlanEventEvent) {
        when (event) {
            is PlanEventEvent.EventTypeSelected -> _state.setState { it.copy(eventType = event.value) }
            is PlanEventEvent.DateSelected -> _state.setState { it.copy(date = event.value) }
            is PlanEventEvent.TimeSelected -> _state.setState { it.copy(time = event.value) }
            is PlanEventEvent.LocationChanged -> _state.setState { it.copy(location = event.value) }
            is PlanEventEvent.GuestsChanged -> _state.setState { it.copy(guests = event.value.filter(Char::isDigit).take(5)) }
            is PlanEventEvent.BudgetChanged -> _state.setState { it.copy(budget = event.value.filter(Char::isDigit).take(9)) }
            is PlanEventEvent.NameChanged -> _state.setState { it.copy(name = event.value) }
            PlanEventEvent.Submit -> submit()
            PlanEventEvent.Delete -> delete()
        }
    }

    private fun submit() {
        val form = _state.value
        if (!form.canSubmit) return
        val draft = EventDraft(form.name.trim(), form.eventType, form.date!!, form.time, form.location.trim(), form.guests.toInt(), form.budget.toDouble())
        launchSaving {
            val event = saveEvent(eventId, draft)
            if (eventId == null) {
                _state.value = emptyForm
                _effects.setEffect(PlanEventEffect.Created(event.id))
            } else {
                _effects.setEffect(PlanEventEffect.Saved)
            }
        }
    }

    private fun delete() {
        val id = eventId ?: return
        launchSaving(deleting = true) {
            deleteEvent(id)
            _effects.setEffect(PlanEventEffect.Deleted)
        }
    }

    private fun launchSaving(deleting: Boolean = false, block: suspend () -> Unit) {
        if (_state.value.isSaving) return
        _state.setState { it.copy(isSaving = true, isDeleting = deleting) }
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _effects.setEffect(PlanEventEffect.ShowMessage(e.userMessage()))
            } finally {
                _state.setState { it.copy(isSaving = false, isDeleting = false) }
            }
        }
    }
}
