package com.example.planmy.presentation.plan.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.composables.Divider
import com.example.planmy.presentation.common.composables.FieldLabel
import com.example.planmy.presentation.common.composables.InputBox
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.display
import com.example.planmy.presentation.common.medium
import com.example.planmy.presentation.common.money
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import com.example.planmy.presentation.plan.PlanEventEvent
import com.example.planmy.presentation.plan.PlanEventState
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.ic_calendar_days
import planmy.shared.generated.resources.ic_wallet
import planmy.shared.generated.resources.plan_field_budget
import planmy.shared.generated.resources.plan_field_date_time
import planmy.shared.generated.resources.plan_field_guests
import planmy.shared.generated.resources.plan_field_location
import planmy.shared.generated.resources.plan_field_name
import planmy.shared.generated.resources.plan_guests_suffix
import planmy.shared.generated.resources.plan_helper
import planmy.shared.generated.resources.plan_hint_budget
import planmy.shared.generated.resources.plan_hint_date
import planmy.shared.generated.resources.plan_hint_guests
import planmy.shared.generated.resources.plan_hint_location
import planmy.shared.generated.resources.plan_hint_name

@Composable
fun EventDetailsForm(state: PlanEventState, onEvent: (PlanEventEvent) -> Unit, onPickDateTime: () -> Unit) {
    val date = state.date
    PmCard(padding = 16.dp, spacing = 12.dp, border = BorderStroke(1.dp, PlanMyColors.Line)) {
        FieldLabel(stringResource(Res.string.plan_field_date_time))
        InputBox(
            value = if (date == null) "" else "${date.medium()} · ${state.time.display()}",
            placeholder = stringResource(Res.string.plan_hint_date),
            leadingIcon = Res.drawable.ic_calendar_days,
            showChevron = true,
            onClick = onPickDateTime,
        )
        Divider()
        FieldLabel(stringResource(Res.string.plan_field_location))
        InputBox(state.location, { onEvent(PlanEventEvent.LocationChanged(it)) }, placeholder = stringResource(Res.string.plan_hint_location))
        Divider()
        FieldLabel(stringResource(Res.string.plan_field_guests))
        InputBox(
            value = state.guests,
            onValueChange = { onEvent(PlanEventEvent.GuestsChanged(it)) },
            placeholder = stringResource(Res.string.plan_hint_guests),
            keyboardType = KeyboardType.Number,
            trailing = { if (state.guests.isNotEmpty()) Text(stringResource(Res.string.plan_guests_suffix), style = PlanMyType.Body) },
        )
        Divider()
        FieldLabel(stringResource(Res.string.plan_field_budget))
        InputBox(
            value = state.budget,
            onValueChange = { onEvent(PlanEventEvent.BudgetChanged(it)) },
            placeholder = stringResource(Res.string.plan_hint_budget),
            leadingIcon = Res.drawable.ic_wallet,
            keyboardType = KeyboardType.Number,
            trailing = { state.budget.toDoubleOrNull()?.let { Text(money(it), style = PlanMyType.Meta) } },
        )
        FieldLabel(stringResource(Res.string.plan_field_name))
        InputBox(
            value = state.name,
            onValueChange = { onEvent(PlanEventEvent.NameChanged(it)) },
            placeholder = stringResource(Res.string.plan_hint_name),
            textStyle = PlanMyType.Label.copy(color = PlanMyColors.Lavender),
        )
        Text(stringResource(Res.string.plan_helper), style = PlanMyType.Meta)
    }
}

@Preview
@Composable
private fun EventDetailsFormPreview() = PreviewSurface {
    val event = PreviewData.event
    EventDetailsForm(
        PlanEventState(date = LocalDate(2026, 10, 24), location = event.location, guests = event.guests.toString(), budget = "6000", name = event.name),
        onEvent = {},
        onPickDateTime = {},
    )
}
