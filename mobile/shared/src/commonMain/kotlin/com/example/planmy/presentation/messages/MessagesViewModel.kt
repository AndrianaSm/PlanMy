package com.example.planmy.presentation.messages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planmy.domain.usecase.ObserveConversationsUseCase
import com.example.planmy.domain.usecase.ObserveEventsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** GET /conversations only returns each conversation's last message, so this screen is read-only. */
class MessagesViewModel(
    observeConversations: ObserveConversationsUseCase,
    observeEvents: ObserveEventsUseCase,
) : ViewModel() {
    private val selectedId = MutableStateFlow<Long?>(null)

    val state: StateFlow<MessagesState> = combine(observeConversations(), observeEvents(), selectedId) { conversations, events, id ->
        val conversation = conversations.firstOrNull { it.id == id } ?: conversations.firstOrNull()
        val event = conversation?.let { c -> events.firstOrNull { it.id == c.eventId } }
        MessagesState(
            conversations = conversations,
            selected = conversation,
            event = event,
            booking = event?.bookings?.firstOrNull { it.providerId == conversation.providerId },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MessagesState())

    fun onEvent(event: MessagesEvent) {
        when (event) {
            is MessagesEvent.ConversationSelected -> selectedId.value = event.conversationId
        }
    }
}
