package com.example.planmy.domain.usecase

import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.Provider
import com.example.planmy.domain.model.ServiceCategory
import com.example.planmy.domain.model.bookingTotal
import com.example.planmy.domain.model.localDate
import com.example.planmy.domain.repository.EventRepository
import com.example.planmy.domain.repository.ProviderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class ObserveProvidersUseCase(private val providers: ProviderRepository) {
    operator fun invoke(): StateFlow<List<Provider>> = providers.providers
}

class ObserveProvidersLoadingUseCase(private val providers: ProviderRepository) {
    operator fun invoke(): Flow<Boolean> = providers.isLoading
}

class RefreshProvidersUseCase(private val providers: ProviderRepository) {
    suspend operator fun invoke() = providers.refresh()
}

class GetProviderUseCase(private val providers: ProviderRepository) {
    suspend operator fun invoke(id: Long): Provider = providers.provider(id)
}

/** "All services" plus one filter per category the backend's providers actually have. */
class GetServiceCategoriesUseCase {
    operator fun invoke(providers: List<Provider>): List<ServiceCategory> =
        listOf(ServiceCategory("All services", null)) +
            providers.map { it.category.trim() }.filter { it.isNotEmpty() }
                .distinctBy { it.lowercase() }
                .sortedBy { it.lowercase() }
                .map { ServiceCategory(it.lowercase().replaceFirstChar(Char::uppercase), it) }
}

class FilterProvidersUseCase {
    operator fun invoke(providers: List<Provider>, category: ServiceCategory?, query: String): List<Provider> {
        val text = query.trim()
        return providers.filter { provider ->
            (category == null || category.matches(provider)) &&
                (text.isEmpty() || listOfNotNull(provider.name, provider.category, provider.description, provider.location)
                    .any { it.contains(text, ignoreCase = true) })
        }
    }
}

/** Books [provider] at its listed price for the day of [event]. */
class BookServiceUseCase(private val events: EventRepository) {
    suspend operator fun invoke(event: Event, provider: Provider) {
        val price = requireNotNull(provider.bookingTotal(event.guests)) { "${provider.name} only gives prices on request." }
        events.bookService(event.id, provider.id, price, event.localDate())
    }
}
