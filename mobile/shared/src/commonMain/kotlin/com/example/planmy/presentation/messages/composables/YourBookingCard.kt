package com.example.planmy.presentation.messages.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
import com.example.planmy.presentation.common.theme.PlanMyType
import com.example.planmy.presentation.common.titleCase
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.guests
import planmy.shared.generated.resources.messages_your_booking

@Composable
fun YourBookingCard(booking: Booking, event: Event) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(stringResource(Res.string.messages_your_booking), style = PlanMyType.Caption)
        PmCard {
            BookingRow(
                imageUrl = booking.imageUrl,
                title = booking.providerName,
                meta = listOfNotNull(
                    (parseDate(booking.serviceDate) ?: event.localDate())?.short(),
                    pluralStringResource(Res.plurals.guests, event.guests, event.guests),
                ).joinToString(" · "),
                status = booking.status.titleCase(),
                price = money(booking.price),
            )
        }
    }
}

@Preview
@Composable
private fun YourBookingCardPreview() = PreviewSurface { YourBookingCard(PreviewData.booking, PreviewData.event) }
