package com.example.planmy.domain.usecase

import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class ObserveConversationsUseCase(private val conversations: ConversationRepository) {
    operator fun invoke(): StateFlow<List<Conversation>> = conversations.conversations
}

class ObserveConversationsLoadingUseCase(private val conversations: ConversationRepository) {
    operator fun invoke(): Flow<Boolean> = conversations.isLoading
}

class RefreshConversationsUseCase(private val conversations: ConversationRepository) {
    suspend operator fun invoke() = conversations.refresh()
}

/** The conversation with [providerId], preferring the one for [eventId]. */
class FindConversationUseCase(private val conversations: ConversationRepository) {
    operator fun invoke(providerId: Long, eventId: Long?): Conversation? {
        val all = conversations.conversations.value.filter { it.providerId == providerId }
        return all.firstOrNull { it.eventId == eventId } ?: all.firstOrNull()
    }
}
