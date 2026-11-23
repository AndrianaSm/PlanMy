package com.example.planmy.presentation.plan.composables

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.planmy.domain.model.today
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyTheme
import com.example.planmy.presentation.common.theme.PlanMyType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.action_cancel
import planmy.shared.generated.resources.plan_picker_done
import planmy.shared.generated.resources.plan_picker_next
import planmy.shared.generated.resources.plan_start_time

/** Date picker, then a start-time picker. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerDialog(
    initialDate: LocalDate?,
    initialTime: LocalTime,
    onDateSelected: (LocalDate) -> Unit,
    onTimeSelected: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    var pickingTime by remember { mutableStateOf(false) }
    if (!pickingTime) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = (initialDate ?: today()).toEpochDays() * MILLIS_PER_DAY)
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { onDateSelected(LocalDate.fromEpochDays((it / MILLIS_PER_DAY).toInt())) }
                    pickingTime = true
                }) { Text(stringResource(Res.string.plan_picker_next)) }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) } },
        ) { DatePicker(dateState) }
    } else {
        val timeState = rememberTimePickerState(initialHour = initialTime.hour, initialMinute = initialTime.minute)
        AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = { onTimeSelected(LocalTime(timeState.hour, timeState.minute)); onDismiss() }) {
                    Text(stringResource(Res.string.plan_picker_done))
                }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) } },
            title = { Text(stringResource(Res.string.plan_start_time), style = PlanMyType.Section) },
            text = { TimePicker(timeState) },
            containerColor = PlanMyColors.Paper,
        )
    }
}

private const val MILLIS_PER_DAY = 86_400_000L

@Preview
@Composable
private fun DateTimePickerDialogPreview() = PlanMyTheme {
    DateTimePickerDialog(LocalDate(2026, 10, 24), LocalTime(18, 0), {}, {}, {})
}
