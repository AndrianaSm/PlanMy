package com.example.planmy.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planmy.domain.usecase.ObserveCurrentUserUseCase
import com.example.planmy.domain.usecase.ObserveEventsLoadingUseCase
import com.example.planmy.domain.usecase.ObserveProfileSummaryUseCase
import com.example.planmy.domain.usecase.SignOutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    observeCurrentUser: ObserveCurrentUserUseCase,
    observeProfileSummary: ObserveProfileSummaryUseCase,
    observeEventsLoading: ObserveEventsLoadingUseCase,
    private val signOut: SignOutUseCase,
) : ViewModel() {
    private val isSigningOut = MutableStateFlow(false)

    val state: StateFlow<ProfileState> = combine(observeCurrentUser(), observeProfileSummary(), isSigningOut, observeEventsLoading()) { user, summary, signingOut, loading ->
        ProfileState(user, summary, signingOut, isLoading = loading && summary.nextEvent == null && summary.bookings == 0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileState())

    fun onEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.SignOut -> {
                if (isSigningOut.value) return
                isSigningOut.value = true
                // The local session is cleared even if the server call fails; the app shell reacts to that.
                viewModelScope.launch {
                    runCatching { signOut() }
                    isSigningOut.value = false
                }
            }
        }
    }
}
