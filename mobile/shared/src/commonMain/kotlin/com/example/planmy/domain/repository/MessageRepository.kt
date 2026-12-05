package com.example.planmy.domain.repository

import com.example.planmy.domain.model.ChatMessage
import com.example.planmy.domain.model.Conversation
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    /** The messages of [conversation], oldest first. */
    fun messages(conversation: Conversation): Flow<List<ChatMessage>>

    /** Sends [text] from the user to the provider of [conversation]. */
    suspend fun send(conversation: Conversation, text: String)

    fun clear()
}
