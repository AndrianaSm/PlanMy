package com.example.planmy.presentation.events.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.localDate
import com.example.planmy.presentation.common.compact
import com.example.planmy.presentation.common.composables.Photo
import com.example.planmy.presentation.common.composables.PhotoKind
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.parseTime
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyType
import com.example.planmy.presentation.common.withWeekday
import org.jetbrains.compose.resources.pluralStringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.guests

/** Cover photo with date, time, place and guest count. */
@Composable
fun EventCover(event: Event) {
    PmCard(padding = 10.dp, spacing = 12.dp) {
        Photo(event.bookings.firstOrNull()?.imageUrl, Modifier.fillMaxWidth().height(152.dp), 22.dp, PhotoKind.Event)
        Row(Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, bottom = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                listOfNotNull(event.localDate()?.withWeekday(), parseTime(event.time)?.compact()).joinToString(" · "),
                style = PlanMyType.Label.copy(fontWeight = FontWeight.Medium),
            )
            Text(
                "${event.location.substringBefore(",")} · ${pluralStringResource(Res.plurals.guests, event.guests, event.guests)}",
                style = PlanMyType.Meta.copy(fontSize = PlanMyType.Label.fontSize),
            )
        }
    }
}

@Preview
@Composable
private fun EventCoverPreview() = PreviewSurface { EventCover(PreviewData.event) }
