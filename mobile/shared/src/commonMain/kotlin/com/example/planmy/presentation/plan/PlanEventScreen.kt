package com.example.planmy.presentation.plan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.planmy.presentation.common.UiText
import com.example.planmy.presentation.common.composables.ButtonKind
import com.example.planmy.presentation.common.composables.PmButton
import com.example.planmy.presentation.common.composables.ScreenScaffold
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.theme.PlanMyTheme
import com.example.planmy.presentation.plan.composables.DateTimePickerDialog
import com.example.planmy.presentation.plan.composables.DeleteEventDialog
import com.example.planmy.presentation.plan.composables.EventDetailsForm
import com.example.planmy.presentation.plan.composables.EventTypeSelector
import com.example.planmy.presentation.plan.composables.PlanHero
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.ic_sparkles
import planmy.shared.generated.resources.plan_delete
import planmy.shared.generated.resources.plan_find_providers
import planmy.shared.generated.resources.plan_save
import planmy.shared.generated.resources.plan_title
import planmy.shared.generated.resources.plan_title_edit

/** "Plan your event" (Home tab) or "Edit event", depending on how the ViewModel was created. */
@Composable
fun PlanEventScreen(
    viewModel: PlanEventViewModel,
    onCreated: (Long) -> Unit,
    onSaved: () -> Unit,
    onDeleted: () -> Unit,
    onMessage: (UiText) -> Unit,
    onBack: (() -> Unit)?,
    topBar: (@Composable () -> Unit)? = null,
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is PlanEventEffect.Created -> onCreated(effect.eventId)
                PlanEventEffect.Saved -> onSaved()
                PlanEventEffect.Deleted -> onDeleted()
                is PlanEventEffect.ShowMessage -> onMessage(effect.text)
            }
        }
    }
    PlanEventContent(state, viewModel::onEvent, onBack, topBar)
}

@Composable
private fun PlanEventContent(
    state: PlanEventState,
    onEvent: (PlanEventEvent) -> Unit,
    onBack: (() -> Unit)?,
    topBar: (@Composable () -> Unit)?,
) {
    var pickDateTime by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    ScreenScaffold(
        title = stringResource(if (state.isEditing) Res.string.plan_title_edit else Res.string.plan_title),
        onBack = onBack,
        topBar = topBar,
    ) {
        if (!state.isEditing) PlanHero()
        EventTypeSelector(state.eventTypes, state.eventType) { onEvent(PlanEventEvent.EventTypeSelected(it)) }
        EventDetailsForm(state, onEvent, onPickDateTime = { pickDateTime = true })
        if (!state.isEditing) {
            PmButton(
                stringResource(Res.string.plan_find_providers),
                { onEvent(PlanEventEvent.Submit) },
                enabled = state.canSubmit,
                trailingIcon = Res.drawable.ic_sparkles,
                loading = state.isSaving,
            )
        } else {
            PmButton(
                stringResource(Res.string.plan_save),
                { onEvent(PlanEventEvent.Submit) },
                enabled = state.canSubmit,
                loading = state.isSaving && !state.isDeleting,
            )
            PmButton(
                stringResource(Res.string.plan_delete),
                { confirmDelete = true },
                kind = ButtonKind.Soft,
                enabled = !state.isSaving,
                loading = state.isDeleting,
            )
        }
    }

    if (pickDateTime) {
        DateTimePickerDialog(
            initialDate = state.date,
            initialTime = state.time,
            onDateSelected = { onEvent(PlanEventEvent.DateSelected(it)) },
            onTimeSelected = { onEvent(PlanEventEvent.TimeSelected(it)) },
            onDismiss = { pickDateTime = false },
        )
    }
    if (confirmDelete && state.isEditing) {
        DeleteEventDialog(
            eventName = state.originalName,
            onConfirm = { confirmDelete = false; onEvent(PlanEventEvent.Delete) },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Preview
@Composable
private fun PlanEventContentPreview() = PlanMyTheme {
    PlanEventContent(PlanEventState(location = PreviewData.event.location, guests = "40"), {}, null, null)
}
