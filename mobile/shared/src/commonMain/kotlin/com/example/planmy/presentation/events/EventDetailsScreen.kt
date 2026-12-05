package com.example.planmy.presentation.events

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.bookedTotal
import com.example.planmy.presentation.common.UiText
import com.example.planmy.presentation.common.composables.ButtonKind
import com.example.planmy.presentation.common.composables.LoadingDetails
import com.example.planmy.presentation.common.composables.PmButton
import com.example.planmy.presentation.common.composables.ScreenScaffold
import com.example.planmy.presentation.common.composables.SectionHeading
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.theme.PlanMyTheme
import com.example.planmy.presentation.common.theme.PlanMyType
import com.example.planmy.presentation.events.composables.AddServicesButton
import com.example.planmy.presentation.events.composables.BookingSummaryCard
import com.example.planmy.presentation.events.composables.BudgetCard
import com.example.planmy.presentation.events.composables.EventCover
import com.example.planmy.presentation.events.composables.ServiceCard
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.action_explore_services
import planmy.shared.generated.resources.event_edit_details
import planmy.shared.generated.resources.event_services
import planmy.shared.generated.resources.event_services_for
import planmy.shared.generated.resources.ic_arrow_right
import planmy.shared.generated.resources.loading

@Composable
fun EventDetailsScreen(
    viewModel: EventDetailsViewModel,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenExplore: () -> Unit,
    onMessage: (UiText) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                EventDetailsEffect.OpenExplore -> onOpenExplore()
                is EventDetailsEffect.ShowMessage -> onMessage(effect.text)
            }
        }
    }
    EventDetailsContent(state, viewModel::onEvent, onBack, onEdit)
}

@Composable
private fun EventDetailsContent(
    state: EventDetailsState,
    onEvent: (EventDetailsEvent) -> Unit,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
) {
    val event = state.event
    if (event == null) {
        ScreenScaffold(stringResource(Res.string.loading), onBack) { LoadingDetails() }
        return
    }
    val bookings = event.bookings
    ScreenScaffold(
        title = event.name,
        onBack = onBack,
        headerAction = {
            Text(
                stringResource(Res.string.event_edit_details),
                style = PlanMyType.Link,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onEdit(event.id) },
            )
        },
    ) {
        EventCover(event)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeading(
                stringResource(Res.string.event_services_for, event.name),
                pluralStringResource(Res.plurals.event_services, bookings.size, bookings.size),
            )
            AddServicesButton { onEvent(EventDetailsEvent.AddServices) }
        }
        if (bookings.isNotEmpty()) {
            BookingSummaryCard(bookings, state.bookedTotal)
            bookings.forEach { ServiceCard(it, event) }
        }
        BudgetCard(booked = state.bookedTotal, budget = event.budget, left = state.budgetLeft)
        PmButton(
            stringResource(Res.string.action_explore_services),
            { onEvent(EventDetailsEvent.AddServices) },
            kind = ButtonKind.Soft,
            trailingIcon = Res.drawable.ic_arrow_right,
        )
    }
}

@Preview
@Composable
private fun EventDetailsContentPreview() = PlanMyTheme {
    val event = PreviewData.event
    EventDetailsContent(EventDetailsState(event, event.bookedTotal, event.budget - event.bookedTotal), {}, {}, {})
}
