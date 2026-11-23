package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.action_plan_event
import planmy.shared.generated.resources.explore_plan_body
import planmy.shared.generated.resources.explore_plan_title

@Composable
fun EmptyState(title: String, body: String, action: String? = null, onAction: (() -> Unit)? = null) {
    PmCard(padding = 24.dp, spacing = 10.dp) {
        Text(title, style = PlanMyType.CardTitle)
        Text(body, style = PlanMyType.BodyMuted)
        if (action != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            PmButton(action, onAction, kind = ButtonKind.Soft)
        }
    }
}

@Preview
@Composable
private fun EmptyStatePreview() = PreviewSurface {
    EmptyState(
        stringResource(Res.string.explore_plan_title),
        stringResource(Res.string.explore_plan_body),
        stringResource(Res.string.action_plan_event),
    ) {}
}
