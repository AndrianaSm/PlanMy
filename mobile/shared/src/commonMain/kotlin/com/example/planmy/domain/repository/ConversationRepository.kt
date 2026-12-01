package com.example.planmy.domain.repository

import com.example.planmy.domain.model.Conversation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ConversationRepository {
    val conversations: StateFlow<List<Conversation>>

    /** True while the conversations are being loaded. */
    val isLoading: Flow<Boolean>

    suspend fun refresh()
    fun clear()
}
