package com.example.planmy.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Counts running loads, so overlapping refreshes keep [isLoading] true until the last one ends. */
internal class LoadingCounter {
    private val running = MutableStateFlow(0)
    val isLoading: Flow<Boolean> = running.map { it > 0 }.distinctUntilChanged()

    suspend fun <T> track(block: suspend () -> T): T {
        running.update { it + 1 }
        try {
            return block()
        } finally {
            running.update { it - 1 }
        }
    }
}
