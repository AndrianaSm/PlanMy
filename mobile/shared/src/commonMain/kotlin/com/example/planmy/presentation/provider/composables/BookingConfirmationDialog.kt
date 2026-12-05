package com.example.planmy.presentation.provider.composables

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.Provider
import com.example.planmy.domain.model.bookingTotal
import com.example.planmy.domain.model.localDate
import com.example.planmy.presentation.common.medium
import com.example.planmy.presentation.common.moneyOrRequest
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyTheme
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.action_cancel
import planmy.shared.generated.resources.provider_confirm_action
import planmy.shared.generated.resources.provider_confirm_title

/** The MVP's "payment" step: confirming sends the booking to the backend. */
@Composable
fun BookingConfirmationDialog(provider: Provider, event: Event, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(Res.string.provider_confirm_action)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) } },
        title = { Text(stringResource(Res.string.provider_confirm_title, provider.name), style = PlanMyType.Section) },
        text = {
            Text(
                listOfNotNull(event.name, event.localDate()?.medium(), moneyOrRequest(provider.bookingTotal(event.guests))).joinToString(" · "),
                style = PlanMyType.BodyMuted,
            )
        },
        containerColor = PlanMyColors.Paper,
    )
}

@Preview
@Composable
private fun BookingConfirmationDialogPreview() = PlanMyTheme { BookingConfirmationDialog(PreviewData.provider, PreviewData.event, {}, {}) }
