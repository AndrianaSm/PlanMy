package com.example.planmy.presentation.plan

import com.example.planmy.presentation.common.UiText
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** Suggestions for the free-text eventType the backend stores. */
val EventTypeOptions = listOf("Birthday", "Wedding", "Party", "Conference", "Graduation", "Other")

data class PlanEventState(
    val isEditing: Boolean = false,
    val originalName: String = "",
    val eventTypes: List<String> = EventTypeOptions,
    val eventType: String = "Birthday",
    val date: LocalDate? = null,
    val time: LocalTime = LocalTime(18, 0),
    val location: String = "",
    val guests: String = "",
    val budget: String = "",
    val name: String = "",
    val isSaving: Boolean = false,
    /** The running save is a delete (so only the Delete button shows a spinner). */
    val isDeleting: Boolean = false,
) {
    val canSubmit: Boolean
        get() = !isSaving && name.isNotBlank() && location.isNotBlank() && date != null &&
            (guests.toIntOrNull() ?: 0) > 0 && budget.toDoubleOrNull() != null
}

sealed interface PlanEventEvent {
    data class EventTypeSelected(val value: String) : PlanEventEvent
    data class DateSelected(val value: LocalDate) : PlanEventEvent
    data class TimeSelected(val value: LocalTime) : PlanEventEvent
    data class LocationChanged(val value: String) : PlanEventEvent
    data class GuestsChanged(val value: String) : PlanEventEvent
    data class BudgetChanged(val value: String) : PlanEventEvent
    data class NameChanged(val value: String) : PlanEventEvent
    data object Submit : PlanEventEvent
    data object Delete : PlanEventEvent
}

sealed interface PlanEventEffect {
    data class Created(val eventId: Long) : PlanEventEffect
    data object Saved : PlanEventEffect
    data object Deleted : PlanEventEffect
    data class ShowMessage(val text: UiText) : PlanEventEffect
}
