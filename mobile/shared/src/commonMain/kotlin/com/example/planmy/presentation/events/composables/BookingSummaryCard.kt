package com.example.planmy.presentation.events.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Booking
import com.example.planmy.domain.model.bookedTotal
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.composables.Tag
import com.example.planmy.presentation.common.composables.TagTone
import com.example.planmy.presentation.common.label
import com.example.planmy.presentation.common.money
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.event_confirmed_services
import planmy.shared.generated.resources.event_services_booked
import planmy.shared.generated.resources.event_total_booked

/** Navy summary: confirmed count, total booked and number of services. */
@Composable
fun BookingSummaryCard(bookings: List<Booking>, bookedTotal: Double) {
    val confirmed = bookings.count { it.status.equals("CONFIRMED", ignoreCase = true) }
    PmCard(color = PlanMyColors.Navy, corner = 22.dp, padding = 20.dp, spacing = 16.dp) {
        Tag(pluralStringResource(Res.plurals.event_confirmed_services, confirmed, confirmed), TagTone.Orange)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Metric(stringResource(Res.string.event_total_booked), money(bookedTotal), PlanMyColors.Paper, Modifier.weight(1f))
            Metric(stringResource(Res.string.event_services_booked), bookings.size.toString(), PlanMyColors.Orange, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Metric(label: String, value: String, color: Color, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = PlanMyType.Meta.copy(color = PlanMyColors.SoftLavender))
        Text(value, style = PlanMyType.BigNumber.copy(color = color), maxLines = 1)
    }
}

@Preview
@Composable
private fun BookingSummaryCardPreview() = PreviewSurface { BookingSummaryCard(listOf(PreviewData.booking), PreviewData.booking.price) }
