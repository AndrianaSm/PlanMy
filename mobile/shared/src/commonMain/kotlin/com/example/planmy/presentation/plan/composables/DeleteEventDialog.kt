package com.example.planmy.presentation.plan.composables

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyTheme
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.plan_delete_body
import planmy.shared.generated.resources.plan_delete_confirm
import planmy.shared.generated.resources.plan_delete_keep
import planmy.shared.generated.resources.plan_delete_title

@Composable
fun DeleteEventDialog(eventName: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(Res.string.plan_delete_confirm), color = PlanMyColors.Error) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.plan_delete_keep)) } },
        title = { Text(stringResource(Res.string.plan_delete_title, eventName), style = PlanMyType.Section) },
        text = { Text(stringResource(Res.string.plan_delete_body), style = PlanMyType.BodyMuted.copy(fontSize = 13.sp)) },
        containerColor = PlanMyColors.Paper,
    )
}

@Preview
@Composable
private fun DeleteEventDialogPreview() = PlanMyTheme { DeleteEventDialog(PreviewData.event.name, {}, {}) }
