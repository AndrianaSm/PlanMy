package com.example.planmy.data.repository

import com.example.planmy.data.network.PlanMyApi
import com.example.planmy.domain.model.Provider
import com.example.planmy.domain.repository.ProviderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProviderRepositoryImpl(private val api: PlanMyApi) : ProviderRepository {
    private val _providers = MutableStateFlow<List<Provider>>(emptyList())
    override val providers: StateFlow<List<Provider>> = _providers.asStateFlow()
    private val loading = LoadingCounter()
    override val isLoading: Flow<Boolean> = loading.isLoading

    override suspend fun refresh() = loading.track {
        _providers.value = api.providers()
    }

    override suspend fun provider(id: Long): Provider = api.provider(id).also { fresh ->
        _providers.update { list -> list.map { if (it.id == id) fresh else it } }
    }
}
