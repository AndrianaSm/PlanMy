package com.example.planmy.data.repository

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LoadingCounterTest {
    @Test
    fun staysLoadingUntilTheLastOverlappingLoadEnds() = runTest {
        val counter = LoadingCounter()
        val first = CompletableDeferred<Unit>()
        val second = CompletableDeferred<Unit>()
        launch { counter.track { first.await() } }
        launch { counter.track { second.await() } }
        advanceUntilIdle()
        assertTrue(counter.isLoading.first())

        first.complete(Unit)
        advanceUntilIdle()
        assertTrue(counter.isLoading.first())

        second.complete(Unit)
        advanceUntilIdle()
        assertFalse(counter.isLoading.first())
    }

    @Test
    fun stopsLoadingWhenTheLoadFails() = runTest {
        val counter = LoadingCounter()
        assertFailsWith<IllegalStateException> { counter.track { error("network down") } }
        assertFalse(counter.isLoading.first())
    }

    @Test
    fun returnsTheLoadResult() = runTest {
        assertEquals(42, LoadingCounter().track { 42 })
    }
}
