package com.example.planmy.presentation.provider.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.Provider
import com.example.planmy.domain.model.localDate
import com.example.planmy.presentation.common.composables.BookingRow
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.composables.PhotoKind
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.short
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import com.example.planmy.presentation.common.titleCase
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.guests
import planmy.shared.generated.resources.provider_booking_kind
import planmy.shared.generated.resources.provider_booking_kind_changeable
import planmy.shared.generated.resources.provider_choose_event

/** The event a booking is for; tap to choose another when there are several. */
@Composable
fun EventPicker(events: List<Event>, selected: Event?, provider: Provider, onSelect: (Long) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val kind = provider.category.titleCase()
    Box {
        PmCard(onClick = { if (events.size > 1) open = true }, border = BorderStroke(1.dp, PlanMyColors.Line)) {
            BookingRow(
                imageUrl = selected?.bookings?.firstOrNull()?.imageUrl,
                title = selected?.name ?: stringResource(Res.string.provider_choose_event),
                meta = listOfNotNull(
                    selected?.localDate()?.short(),
                    selected?.let { pluralStringResource(Res.plurals.guests, it.guests, it.guests) },
                ).joinToString(" · "),
                status = stringResource(if (events.size > 1) Res.string.provider_booking_kind_changeable else Res.string.provider_booking_kind, kind),
                price = null,
                photoKind = PhotoKind.Event,
            )
        }
        DropdownMenu(open, onDismissRequest = { open = false }, containerColor = PlanMyColors.Paper) {
            events.forEach { event ->
                DropdownMenuItem(
                    text = { Text(listOfNotNull(event.name, event.localDate()?.short()).joinToString(" · "), style = PlanMyType.Body) },
                    onClick = { onSelect(event.id); open = false },
                )
            }
        }
    }
}

@Preview
@Composable
private fun EventPickerPreview() = PreviewSurface {
    EventPicker(listOf(PreviewData.event, PreviewData.emptyEvent), PreviewData.event, PreviewData.provider) {}
}
