package com.example.planmy.presentation.events.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.EventStatus
import com.example.planmy.domain.model.bookedTotal
import com.example.planmy.domain.model.bookingCount
import com.example.planmy.domain.model.localDate
import com.example.planmy.presentation.common.composables.BookingRow
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.composables.PhotoKind
import com.example.planmy.presentation.common.composables.Tag
import com.example.planmy.presentation.common.composables.TagTone
import com.example.planmy.presentation.common.label
import com.example.planmy.presentation.common.medium
import com.example.planmy.presentation.common.money
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.events_no_services
import planmy.shared.generated.resources.events_services_booked

@Composable
fun EventCard(event: Event, onClick: () -> Unit) {
    val booked = event.bookingCount
    val total = event.bookedTotal
    PmCard(onClick = onClick, spacing = 4.dp) {
        BookingRow(
            imageUrl = event.bookings.firstOrNull()?.imageUrl,
            title = event.name,
            meta = event.localDate()?.medium() ?: event.date,
            status = event.status.takeIf { it != EventStatus.PLANNING }?.label(),
            statusColor = if (event.status == EventStatus.CANCELLED) PlanMyColors.Muted else PlanMyColors.Sage,
            price = money(if (total > 0) total else event.budget),
            photoKind = PhotoKind.Event,
        )
        Row(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Tag(
                if (booked == 0) stringResource(Res.string.events_no_services)
                else pluralStringResource(Res.plurals.events_services_booked, booked, booked),
            )
            if (event.status == EventStatus.PLANNING) Tag(event.status.label(), TagTone.Orange)
        }
    }
}

@Preview
@Composable
private fun EventCardPreview() = PreviewSurface {
    EventCard(PreviewData.event) {}
    EventCard(PreviewData.emptyEvent) {}
}
