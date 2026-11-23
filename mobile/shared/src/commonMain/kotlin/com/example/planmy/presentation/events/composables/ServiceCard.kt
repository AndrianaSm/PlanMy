package com.example.planmy.presentation.events.composables

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.planmy.domain.model.Booking
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.localDate
import com.example.planmy.presentation.common.composables.BookingRow
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.money
import com.example.planmy.presentation.common.parseDate
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.short
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.titleCase
import org.jetbrains.compose.resources.pluralStringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.guests

@Composable
fun ServiceCard(booking: Booking, event: Event) {
    val serviceDate = parseDate(booking.serviceDate) ?: event.localDate()
    PmCard {
        BookingRow(
            imageUrl = booking.imageUrl,
            title = booking.providerName,
            meta = listOfNotNull(
                booking.category?.titleCase(),
                serviceDate?.short(),
                pluralStringResource(Res.plurals.guests, event.guests, event.guests),
            ).joinToString(" · "),
            status = booking.status.titleCase(),
            statusColor = if (booking.status.equals("CANCELLED", ignoreCase = true)) PlanMyColors.Muted else PlanMyColors.Sage,
            price = money(booking.price),
        )
    }
}

@Preview
@Composable
private fun ServiceCardPreview() = PreviewSurface { ServiceCard(PreviewData.booking, PreviewData.event) }
