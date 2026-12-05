package com.example.planmy.presentation.messages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.composables.EmptyState
import com.example.planmy.presentation.common.composables.LoadingList
import com.example.planmy.presentation.common.composables.ScreenHeader
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.theme.PlanMyTheme
import com.example.planmy.presentation.messages.composables.ConversationHeader
import com.example.planmy.presentation.messages.composables.ConversationTabs
import com.example.planmy.presentation.messages.composables.MessageInput
import com.example.planmy.presentation.messages.composables.MessageThread
import com.example.planmy.presentation.messages.composables.YourBookingCard
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.action_explore_services
import planmy.shared.generated.resources.messages_empty_body
import planmy.shared.generated.resources.messages_empty_title
import planmy.shared.generated.resources.messages_title

@Composable
fun MessagesScreen(
    viewModel: MessagesViewModel,
    initialConversationId: Long?,
    onExplore: () -> Unit,
    topBar: @Composable () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(initialConversationId) {
        initialConversationId?.let { viewModel.onEvent(MessagesEvent.ConversationSelected(it)) }
    }
    MessagesContent(state, viewModel::onEvent, onExplore, topBar)
}

@Composable
private fun MessagesContent(
    state: MessagesState,
    onEvent: (MessagesEvent) -> Unit,
    onExplore: () -> Unit,
    topBar: @Composable () -> Unit,
) {
    val selected = state.selected
    val scroll = rememberScrollState()
    // Keep the newest message in view when one is sent or received.
    LaunchedEffect(selected?.id, state.messages.size) { scroll.animateScrollTo(scroll.maxValue) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(scroll)) {
            topBar()
            ScreenHeader(stringResource(Res.string.messages_title))
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 6.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                if (state.isLoading) {
                    LoadingList(count = 3, lines = 2)
                    return@Column
                }
                if (selected == null) {
                    EmptyState(
                        stringResource(Res.string.messages_empty_title),
                        stringResource(Res.string.messages_empty_body),
                        stringResource(Res.string.action_explore_services),
                        onExplore,
                    )
                    return@Column
                }
                ConversationTabs(state.conversations, selected) { onEvent(MessagesEvent.ConversationSelected(it)) }
                ConversationHeader(selected)
                val event = state.event
                val booking = state.booking
                if (event != null && booking != null) YourBookingCard(booking, event)
                MessageThread(state.messages, selected.providerName)
            }
        }
        if (selected != null) {
            MessageInput(
                value = state.draft,
                canSend = state.canSend,
                onValueChange = { onEvent(MessagesEvent.DraftChanged(it)) },
                onSend = { onEvent(MessagesEvent.SendClicked) },
            )
        }
    }
}

@Preview
@Composable
private fun MessagesContentPreview() = PlanMyTheme {
    val state = MessagesState(listOf(PreviewData.conversation), PreviewData.conversation, PreviewData.event, PreviewData.booking, PreviewData.messages, "See you then!")
    MessagesContent(state, {}, {}, {})
}

@Preview
@Composable
private fun MessagesLoadingPreview() = PlanMyTheme { MessagesContent(MessagesState(isLoading = true), {}, {}, {}) }
