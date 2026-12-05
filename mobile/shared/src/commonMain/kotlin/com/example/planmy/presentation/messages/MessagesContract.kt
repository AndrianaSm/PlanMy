package com.example.planmy.presentation.messages

import com.example.planmy.domain.model.Booking
import com.example.planmy.domain.model.ChatMessage
import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.model.Event

data class MessagesState(
    val conversations: List<Conversation> = emptyList(),
    val selected: Conversation? = null,
    val event: Event? = null,
    val booking: Booking? = null,
    val messages: List<ChatMessage> = emptyList(),
    val draft: String = "",
    /** The conversations are still loading. */
    val isLoading: Boolean = false,
) {
    val canSend: Boolean get() = selected != null && draft.isNotBlank()
}

sealed interface MessagesEvent {
    data class ConversationSelected(val conversationId: Long) : MessagesEvent
    data class DraftChanged(val text: String) : MessagesEvent
    data object SendClicked : MessagesEvent
}
