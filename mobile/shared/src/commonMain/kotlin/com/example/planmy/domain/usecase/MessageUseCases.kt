package com.example.planmy.domain.usecase

import com.example.planmy.domain.model.ChatMessage
import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow

class ObserveMessagesUseCase(private val messages: MessageRepository) {
    operator fun invoke(conversation: Conversation): Flow<List<ChatMessage>> = messages.messages(conversation)
}

class SendMessageUseCase(private val messages: MessageRepository) {
    /** Blank messages are ignored. */
    suspend operator fun invoke(conversation: Conversation, text: String) {
        val trimmed = text.trim()
        if (trimmed.isNotEmpty()) messages.send(conversation, trimmed)
    }
}
