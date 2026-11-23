package com.example.planmy.presentation.explore.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.localDate
import com.example.planmy.presentation.common.composables.PmIcon
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.short
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.pluralStringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.guests
import planmy.shared.generated.resources.ic_sparkles

/** "Oct 24 · Brooklyn · 40 guests" for the event being planned. */
@Composable
fun ActiveEventSummary(event: Event) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(PlanMyColors.PaleLavender).padding(15.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PmIcon(Res.drawable.ic_sparkles, 20.dp)
        Text(
            listOfNotNull(
                event.localDate()?.short(),
                event.location.substringBefore(","),
                pluralStringResource(Res.plurals.guests, event.guests, event.guests),
            ).joinToString("  ·  "),
            style = PlanMyType.Label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview
@Composable
private fun ActiveEventSummaryPreview() = PreviewSurface { ActiveEventSummary(PreviewData.event) }
