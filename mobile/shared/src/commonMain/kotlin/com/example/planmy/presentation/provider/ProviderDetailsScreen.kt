package com.example.planmy.presentation.provider

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.UiText
import com.example.planmy.presentation.common.composables.LoadingDetails
import com.example.planmy.presentation.common.composables.Photo
import com.example.planmy.presentation.common.composables.PhotoKind
import com.example.planmy.presentation.common.composables.ScreenScaffold
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.theme.PlanMyTheme
import com.example.planmy.presentation.provider.composables.BookingCard
import com.example.planmy.presentation.provider.composables.BookingConfirmationDialog
import com.example.planmy.presentation.provider.composables.ProviderOverview
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.loading

@Composable
fun ProviderDetailsScreen(
    viewModel: ProviderDetailsViewModel,
    onBack: () -> Unit,
    onServiceAdded: (Long) -> Unit,
    onOpenConversation: (Long) -> Unit,
    onViewEvent: (Long) -> Unit,
    onPlanEvent: () -> Unit,
    onMessage: (UiText) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ProviderDetailsEffect.ServiceAdded -> {
                    onMessage(effect.message)
                    onServiceAdded(effect.eventId)
                }
                is ProviderDetailsEffect.OpenConversation -> onOpenConversation(effect.conversationId)
                is ProviderDetailsEffect.ShowMessage -> onMessage(effect.text)
            }
        }
    }
    ProviderDetailsContent(state, viewModel::onEvent, onBack, onViewEvent, onPlanEvent)
}

@Composable
private fun ProviderDetailsContent(
    state: ProviderDetailsState,
    onEvent: (ProviderDetailsEvent) -> Unit,
    onBack: () -> Unit,
    onViewEvent: (Long) -> Unit,
    onPlanEvent: () -> Unit,
) {
    val provider = state.provider
    if (provider == null) {
        ScreenScaffold(title = stringResource(Res.string.loading), onBack = onBack) { LoadingDetails() }
        return
    }
    ScreenScaffold(title = provider.name, onBack = onBack) {
        Photo(provider.imageUrl, Modifier.fillMaxWidth().height(224.dp), 22.dp, PhotoKind.Provider)
        ProviderOverview(provider, state.bookingEvent?.takeIf { state.fitsGuests })
        BookingCard(state, onEvent, onViewEvent, onPlanEvent)
    }
    val event = state.bookingEvent
    if (state.isConfirmingBooking && event != null) {
        BookingConfirmationDialog(
            provider = provider,
            event = event,
            onConfirm = { onEvent(ProviderDetailsEvent.ConfirmBooking) },
            onDismiss = { onEvent(ProviderDetailsEvent.DismissBooking) },
        )
    }
}

@Preview
@Composable
private fun ProviderDetailsContentPreview() = PlanMyTheme {
    val state = ProviderDetailsState(
        provider = PreviewData.provider,
        events = listOf(PreviewData.emptyEvent),
        bookingEvent = PreviewData.emptyEvent,
        fitsGuests = true,
    )
    ProviderDetailsContent(state, {}, {}, {}, {})
}
