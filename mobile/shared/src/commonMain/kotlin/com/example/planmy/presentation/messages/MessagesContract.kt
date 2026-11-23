package com.example.planmy.presentation.messages

import com.example.planmy.domain.model.Booking
import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.model.Event

data class MessagesState(
    val conversations: List<Conversation> = emptyList(),
    val selected: Conversation? = null,
    val event: Event? = null,
    val booking: Booking? = null,
)

sealed interface MessagesEvent {
    data class ConversationSelected(val conversationId: Long) : MessagesEvent
}
