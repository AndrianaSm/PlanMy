package com.example.planmy.presentation.provider.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.composables.ButtonKind
import com.example.planmy.presentation.common.composables.PmButton
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.composables.Tag
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.priceLabel
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import com.example.planmy.presentation.provider.ProviderDetailsEvent
import com.example.planmy.presentation.provider.ProviderDetailsState
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.action_plan_event
import planmy.shared.generated.resources.price_on_request
import planmy.shared.generated.resources.provider_add_service
import planmy.shared.generated.resources.provider_booking_for
import planmy.shared.generated.resources.provider_contact
import planmy.shared.generated.resources.provider_create_event_first
import planmy.shared.generated.resources.provider_view_booking

/** Price, the event the booking is for, and Contact / Add Service. */
@Composable
fun BookingCard(
    state: ProviderDetailsState,
    onEvent: (ProviderDetailsEvent) -> Unit,
    onViewEvent: (Long) -> Unit,
    onPlanEvent: () -> Unit,
) {
    val provider = state.provider ?: return
    val event = state.bookingEvent
    PmCard(corner = 22.dp, padding = 18.dp, spacing = 14.dp) {
        Text(provider.priceLabel(), style = PlanMyType.Section)
        if (state.events.isEmpty()) {
            Text(stringResource(Res.string.provider_create_event_first), style = PlanMyType.Meta)
            PmButton(stringResource(Res.string.action_plan_event), onPlanEvent, kind = ButtonKind.Soft)
            return@PmCard
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.provider_booking_for), style = PlanMyType.Tag.copy(color = PlanMyColors.Muted))
            EventPicker(state.events, event, provider) { onEvent(ProviderDetailsEvent.EventSelected(it)) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PmButton(stringResource(Res.string.provider_contact), { onEvent(ProviderDetailsEvent.Contact) }, Modifier.weight(1f), kind = ButtonKind.Soft)
            if (state.alreadyBooked && event != null) {
                PmButton(stringResource(Res.string.provider_view_booking), { onViewEvent(event.id) }, Modifier.weight(1f))
            } else {
                PmButton(
                    if (provider.price == null) stringResource(Res.string.price_on_request) else stringResource(Res.string.provider_add_service),
                    { onEvent(ProviderDetailsEvent.AddService) },
                    Modifier.weight(1f),
                    enabled = provider.price != null && event != null,
                    loading = state.isBooking,
                )
            }
        }
    }
}

@Preview
@Composable
private fun BookingCardPreview() = PreviewSurface {
    BookingCard(ProviderDetailsState(PreviewData.provider, listOf(PreviewData.event), PreviewData.event), {}, {}, {})
}
