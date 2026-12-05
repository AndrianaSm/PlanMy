package com.example.planmy.presentation.messages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planmy.domain.usecase.ObserveConversationsLoadingUseCase
import com.example.planmy.domain.usecase.ObserveConversationsUseCase
import com.example.planmy.domain.usecase.ObserveEventsUseCase
import com.example.planmy.domain.usecase.ObserveMessagesUseCase
import com.example.planmy.domain.usecase.SendMessageUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Chats are local for now (see LocalMessageRepository): the backend only returns each conversation's last message. */
@OptIn(ExperimentalCoroutinesApi::class)
class MessagesViewModel(
    observeConversations: ObserveConversationsUseCase,
    observeEvents: ObserveEventsUseCase,
    observeConversationsLoading: ObserveConversationsLoadingUseCase,
    private val observeMessages: ObserveMessagesUseCase,
    private val sendMessage: SendMessageUseCase,
) : ViewModel() {
    private val selectedId = MutableStateFlow<Long?>(null)
    private val draft = MutableStateFlow("")

    private val base = combine(observeConversations(), observeEvents(), selectedId, observeConversationsLoading()) { conversations, events, id, loading ->
        val conversation = conversations.firstOrNull { it.id == id } ?: conversations.firstOrNull()
        val event = conversation?.let { c -> events.firstOrNull { it.id == c.eventId } }
        MessagesState(
            conversations = conversations,
            selected = conversation,
            event = event,
            booking = event?.bookings?.firstOrNull { it.providerId == conversation.providerId },
            isLoading = loading && conversations.isEmpty(),
        )
    }

    private val withMessages = base.flatMapLatest { state ->
        val conversation = state.selected ?: return@flatMapLatest flowOf(state)
        observeMessages(conversation).map { state.copy(messages = it) }
    }

    val state: StateFlow<MessagesState> = combine(withMessages, draft) { state, text -> state.copy(draft = text) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MessagesState())

    fun onEvent(event: MessagesEvent) {
        when (event) {
            is MessagesEvent.ConversationSelected -> {
                if (event.conversationId != selectedId.value) draft.value = ""
                selectedId.value = event.conversationId
            }
            is MessagesEvent.DraftChanged -> draft.value = event.text
            MessagesEvent.SendClicked -> send()
        }
    }

    private fun send() {
        val conversation = state.value.selected ?: return
        val text = draft.value
        if (text.isBlank()) return
        draft.value = ""
        viewModelScope.launch { sendMessage(conversation, text) }
    }
}
