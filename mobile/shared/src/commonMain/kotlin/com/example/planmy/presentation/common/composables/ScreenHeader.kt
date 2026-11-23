package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.action_back
import planmy.shared.generated.resources.explore_curated_for
import planmy.shared.generated.resources.ic_arrow_left

@Composable
fun ScreenHeader(title: String, onBack: (() -> Unit)? = null, subtitle: String? = null, action: (@Composable () -> Unit)? = null) {
    Column(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (onBack != null || action != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    PmIcon(
                        Res.drawable.ic_arrow_left, 19.dp, PlanMyColors.Charcoal,
                        Modifier.clip(CircleShape).clickable(onClick = onBack),
                        contentDescription = stringResource(Res.string.action_back),
                    )
                } else {
                    Spacer(Modifier)
                }
                action?.invoke()
            }
        }
        Text(title, style = PlanMyType.Title)
        if (subtitle != null) {
            Text(subtitle.uppercase(), style = PlanMyType.Caption.copy(color = PlanMyColors.Lavender, fontWeight = FontWeight.SemiBold))
        }
    }
}

@Preview
@Composable
private fun ScreenHeaderPreview() = PreviewSurface {
    ScreenHeader(PreviewData.provider.name, onBack = {}, subtitle = stringResource(Res.string.explore_curated_for, PreviewData.event.name))
}
