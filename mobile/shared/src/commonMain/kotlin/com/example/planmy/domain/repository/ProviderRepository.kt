package com.example.planmy.domain.repository

import com.example.planmy.domain.model.Provider
import kotlinx.coroutines.flow.StateFlow

interface ProviderRepository {
    val providers: StateFlow<List<Provider>>

    suspend fun refresh()
    suspend fun provider(id: Long): Provider
}
