package com.example.planmy.presentation.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planmy.domain.usecase.ObserveEventsLoadingUseCase
import com.example.planmy.domain.usecase.ObserveEventsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MyEventsViewModel(observeEvents: ObserveEventsUseCase, observeEventsLoading: ObserveEventsLoadingUseCase) : ViewModel() {
    val state: StateFlow<MyEventsState> = combine(observeEvents(), observeEventsLoading()) { events, loading ->
        MyEventsState(events, isLoading = loading && events.isEmpty())
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyEventsState())
}
