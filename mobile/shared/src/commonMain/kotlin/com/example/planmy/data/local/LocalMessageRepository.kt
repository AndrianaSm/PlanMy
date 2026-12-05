package com.example.planmy.data.local

import com.example.planmy.domain.model.ChatMessage
import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.repository.MessageRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * PROTOTYPE STAND-IN — the backend has no message routes yet (only GET /conversations with the
 * last message). Chats live in memory: each starts from the conversation's last message, sent
 * messages are kept until sign-out or app restart, and the provider answers with an automatic
 * reply. Replace with an API-backed repository once
 * GET/POST /api/v1/conversations/:id/messages exist.
 */
class LocalMessageRepository(
    private val replyDelay: Duration = 1.5.seconds,
    private val now: () -> String = { Clock.System.now().toString() },
) : MessageRepository {
    private val sent = MutableStateFlow<Map<Long, List<ChatMessage>>>(emptyMap())
    private var nextId = 0

    override fun messages(conversation: Conversation): Flow<List<ChatMessage>> =
        sent.map { seed(conversation) + it[conversation.id].orEmpty() }

    override suspend fun send(conversation: Conversation, text: String) {
        append(conversation.id, text, fromUser = true)
        delay(replyDelay)
        append(conversation.id, AUTO_REPLY, fromUser = false)
    }

    override fun clear() {
        sent.value = emptyMap()
    }

    private fun seed(conversation: Conversation): List<ChatMessage> = listOfNotNull(
        conversation.lastMessage?.let {
            ChatMessage("seed-${conversation.id}", conversation.id, it, fromUser = false, sentAt = conversation.lastMessageAt)
        },
    )

    private fun append(conversationId: Long, text: String, fromUser: Boolean) {
        val message = ChatMessage("local-${nextId++}", conversationId, text, fromUser, now())
        sent.update { it + (conversationId to it[conversationId].orEmpty() + message) }
    }

    private companion object {
        const val AUTO_REPLY = "Thanks for your message! We’ll get back to you as soon as possible."
    }
}
