package com.example.planmy.data.repository

import com.example.planmy.data.network.PlanMyApi
import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConversationRepositoryImpl(private val api: PlanMyApi) : ConversationRepository {
    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    override val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    override suspend fun refresh() {
        _conversations.value = api.conversations()
    }

    override fun clear() {
        _conversations.value = emptyList()
    }
}
