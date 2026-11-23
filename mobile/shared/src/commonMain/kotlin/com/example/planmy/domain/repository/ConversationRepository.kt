package com.example.planmy.domain.repository

import com.example.planmy.domain.model.Conversation
import kotlinx.coroutines.flow.StateFlow

interface ConversationRepository {
    val conversations: StateFlow<List<Conversation>>

    suspend fun refresh()
    fun clear()
}
