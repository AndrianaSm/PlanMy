package com.example.planmy.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planmy.domain.model.ServiceCategory
import com.example.planmy.domain.usecase.FilterProvidersUseCase
import com.example.planmy.domain.usecase.GetServiceCategoriesUseCase
import com.example.planmy.domain.usecase.ObserveActiveEventUseCase
import com.example.planmy.domain.usecase.ObserveProvidersLoadingUseCase
import com.example.planmy.domain.usecase.ObserveProvidersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class ExploreViewModel(
    observeProviders: ObserveProvidersUseCase,
    observeActiveEvent: ObserveActiveEventUseCase,
    observeProvidersLoading: ObserveProvidersLoadingUseCase,
    private val getServiceCategories: GetServiceCategoriesUseCase,
    private val filterProviders: FilterProvidersUseCase,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<ServiceCategory?>(null)

    val state: StateFlow<ExploreState> = combine(observeProviders(), observeActiveEvent(), query, selectedCategory, observeProvidersLoading()) { providers, active, text, category, loading ->
        val categories = getServiceCategories(providers)
        val selected = categories.firstOrNull { it == category } ?: categories.first()
        ExploreState(
            categories = categories,
            selectedCategory = selected,
            query = text,
            allProvidersCount = providers.size,
            providers = filterProviders(providers, selected, text),
            activeEvent = active,
            isLoading = loading && providers.isEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExploreState())

    fun onEvent(event: ExploreEvent) {
        when (event) {
            is ExploreEvent.QueryChanged -> query.update { event.value }
            is ExploreEvent.CategorySelected -> selectedCategory.update { event.category }
        }
    }
}
