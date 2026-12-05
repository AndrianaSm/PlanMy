package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.action_plan_new_event
import planmy.shared.generated.resources.ic_plus
import planmy.shared.generated.resources.ic_sparkles
import planmy.shared.generated.resources.plan_find_providers
import planmy.shared.generated.resources.plan_save

enum class ButtonKind { Primary, Soft, Disabled }

@Composable
fun PmButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    kind: ButtonKind = ButtonKind.Primary,
    trailingIcon: DrawableResource? = null,
    enabled: Boolean = true,
    /** Shows a spinner and ignores taps while the action runs, keeping the button's colour. */
    loading: Boolean = false,
) {
    val (background, content) = when (if (enabled || loading) kind else ButtonKind.Disabled) {
        ButtonKind.Primary -> PlanMyColors.Navy to PlanMyColors.Paper
        ButtonKind.Soft -> PlanMyColors.SoftLavender to PlanMyColors.Lavender
        ButtonKind.Disabled -> PlanMyColors.Line to PlanMyColors.Muted
    }
    Row(
        modifier.height(52.dp).clip(RoundedCornerShape(14.dp)).background(background)
            .clickable(enabled = enabled && !loading, onClick = onClick).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = PlanMyType.Button.copy(color = content), maxLines = 1)
        if (loading) CircularProgressIndicator(Modifier.size(16.dp), color = content, strokeWidth = 2.dp)
        else if (trailingIcon != null) PmIcon(trailingIcon, 16.dp, content)
    }
}

@Preview
@Composable
private fun PmButtonPreview() = PreviewSurface {
    PmButton(stringResource(Res.string.plan_find_providers), {}, trailingIcon = Res.drawable.ic_sparkles)
    PmButton(stringResource(Res.string.action_plan_new_event), {}, kind = ButtonKind.Soft, trailingIcon = Res.drawable.ic_plus)
    PmButton(stringResource(Res.string.plan_save), {}, enabled = false)
    PmButton(stringResource(Res.string.plan_save), {}, trailingIcon = Res.drawable.ic_sparkles, loading = true)
}
