package com.example.planmy.presentation.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planmy.domain.usecase.ObserveEventsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MyEventsViewModel(observeEvents: ObserveEventsUseCase) : ViewModel() {
    val state: StateFlow<MyEventsState> = observeEvents()
        .map(::MyEventsState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyEventsState())
}
