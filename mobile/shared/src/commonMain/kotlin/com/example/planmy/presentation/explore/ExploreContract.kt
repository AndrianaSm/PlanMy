package com.example.planmy.presentation.explore

import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.Provider
import com.example.planmy.domain.model.ServiceCategory

data class ExploreState(
    val categories: List<ServiceCategory> = emptyList(),
    val selectedCategory: ServiceCategory? = null,
    val query: String = "",
    val allProvidersCount: Int = 0,
    val providers: List<Provider> = emptyList(),
    val activeEvent: Event? = null,
    /** The provider catalogue is still loading. */
    val isLoading: Boolean = false,
)

sealed interface ExploreEvent {
    data class QueryChanged(val value: String) : ExploreEvent
    data class CategorySelected(val category: ServiceCategory) : ExploreEvent
}
