package com.example.planmy.presentation.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planmy.core.mvi.setEffect
import com.example.planmy.domain.usecase.ClearUserDataUseCase
import com.example.planmy.domain.usecase.ObserveCurrentUserUseCase
import com.example.planmy.domain.usecase.ObserveSignedInUseCase
import com.example.planmy.domain.usecase.RefreshConversationsUseCase
import com.example.planmy.domain.usecase.RefreshEventsUseCase
import com.example.planmy.domain.usecase.RefreshProfileUseCase
import com.example.planmy.domain.usecase.RefreshProvidersUseCase
import com.example.planmy.presentation.common.userMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Owns the session lifecycle: loads the user's data on sign-in and drops it on sign-out. */
class AppViewModel(
    private val observeSignedIn: ObserveSignedInUseCase,
    observeCurrentUser: ObserveCurrentUserUseCase,
    private val refreshProfile: RefreshProfileUseCase,
    private val refreshEvents: RefreshEventsUseCase,
    private val refreshProviders: RefreshProvidersUseCase,
    private val refreshConversations: RefreshConversationsUseCase,
    private val clearUserData: ClearUserDataUseCase,
) : ViewModel() {
    private val isRefreshing = MutableStateFlow(false)
    private val holdSplash = MutableStateFlow(true)
    private val _effects = Channel<AppEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val state: StateFlow<AppState> = combine(observeSignedIn(), observeCurrentUser(), isRefreshing, holdSplash) { signedIn, user, refreshing, hold ->
        AppState(signedIn, user, refreshing, hold)
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        AppState(isSignedIn = observeSignedIn().value, isRefreshing = observeSignedIn().value, holdSplash = true),
    )

    init {
        viewModelScope.launch {
            delay(MIN_SPLASH_MS)
            holdSplash.value = false
        }
        viewModelScope.launch {
            observeSignedIn().collectLatest { signedIn ->
                if (signedIn) refreshAll() else clearUserData()
            }
        }
    }

    private suspend fun refreshAll() {
        isRefreshing.value = true
        try {
            coroutineScope {
                listOf(refreshProfile::invoke, refreshEvents::invoke, refreshProviders::invoke, refreshConversations::invoke)
                    .forEach { refresh -> launch { report { refresh() } } }
            }
        } finally {
            isRefreshing.value = false
        }
    }

    private suspend fun report(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _effects.setEffect(AppEffect.ShowMessage(e.userMessage()))
        }
    }
}

/** The splash stays at least this long on app start, then crossfades into the app. */
private const val MIN_SPLASH_MS = 1_200L
