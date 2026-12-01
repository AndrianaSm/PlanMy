package com.example.planmy.domain.repository

import com.example.planmy.domain.model.Provider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ProviderRepository {
    val providers: StateFlow<List<Provider>>

    /** True while the provider catalogue is being loaded. */
    val isLoading: Flow<Boolean>

    suspend fun refresh()
    suspend fun provider(id: Long): Provider
}
