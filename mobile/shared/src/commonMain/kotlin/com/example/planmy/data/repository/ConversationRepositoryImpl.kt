package com.example.planmy.data.repository

import com.example.planmy.data.network.PlanMyApi
import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConversationRepositoryImpl(private val api: PlanMyApi) : ConversationRepository {
    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    override val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()
    private val loading = LoadingCounter()
    override val isLoading: Flow<Boolean> = loading.isLoading

    override suspend fun refresh() = loading.track {
        _conversations.value = withProviderImages(api.conversations())
    }

    override fun clear() {
        _conversations.value = emptyList()
    }

    /** Conversations carry no category, so a missing image falls back to the provider's (category) photo. */
    private suspend fun withProviderImages(conversations: List<Conversation>): List<Conversation> {
        if (conversations.all { it.providerImageUrl != null }) return conversations
        val images = api.providers().associate { it.id to it.imageUrl }
        return conversations.map { it.copy(providerImageUrl = it.providerImageUrl ?: images[it.providerId]) }
    }
}
