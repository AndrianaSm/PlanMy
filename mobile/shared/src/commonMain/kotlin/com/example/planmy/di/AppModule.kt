package com.example.planmy.di

import com.example.planmy.data.local.SessionStore
import com.example.planmy.data.local.TokenStore
import com.example.planmy.data.network.PlanMyApi
import com.example.planmy.data.repository.AuthRepositoryImpl
import com.example.planmy.data.local.LocalMessageRepository
import com.example.planmy.data.repository.ConversationRepositoryImpl
import com.example.planmy.data.repository.EventRepositoryImpl
import com.example.planmy.data.repository.ProviderRepositoryImpl
import com.example.planmy.domain.repository.AuthRepository
import com.example.planmy.domain.repository.ConversationRepository
import com.example.planmy.domain.repository.MessageRepository
import com.example.planmy.domain.repository.EventRepository
import com.example.planmy.domain.repository.ProviderRepository
import com.example.planmy.domain.session.PlanningSession
import com.example.planmy.domain.usecase.BookServiceUseCase
import com.example.planmy.domain.usecase.ClearUserDataUseCase
import com.example.planmy.domain.usecase.DeleteEventUseCase
import com.example.planmy.domain.usecase.FilterProvidersUseCase
import com.example.planmy.domain.usecase.FindConversationUseCase
import com.example.planmy.domain.usecase.GetProviderUseCase
import com.example.planmy.domain.usecase.GetServiceCategoriesUseCase
import com.example.planmy.domain.usecase.ObserveActiveEventUseCase
import com.example.planmy.domain.usecase.ObserveConversationsUseCase
import com.example.planmy.domain.usecase.ObserveMessagesUseCase
import com.example.planmy.domain.usecase.ObserveCurrentUserUseCase
import com.example.planmy.domain.usecase.ObserveConversationsLoadingUseCase
import com.example.planmy.domain.usecase.ObserveEventUseCase
import com.example.planmy.domain.usecase.ObserveEventsLoadingUseCase
import com.example.planmy.domain.usecase.ObserveProvidersLoadingUseCase
import com.example.planmy.domain.usecase.ObserveEventsUseCase
import com.example.planmy.domain.usecase.ObserveProfileSummaryUseCase
import com.example.planmy.domain.usecase.ObserveProvidersUseCase
import com.example.planmy.domain.usecase.ObserveSignedInUseCase
import com.example.planmy.domain.usecase.RefreshConversationsUseCase
import com.example.planmy.domain.usecase.SendMessageUseCase
import com.example.planmy.domain.usecase.RefreshEventUseCase
import com.example.planmy.domain.usecase.RefreshEventsUseCase
import com.example.planmy.domain.usecase.RefreshProfileUseCase
import com.example.planmy.domain.usecase.RefreshProvidersUseCase
import com.example.planmy.domain.usecase.SaveEventUseCase
import com.example.planmy.domain.usecase.SelectActiveEventUseCase
import com.example.planmy.domain.usecase.SignInUseCase
import com.example.planmy.domain.usecase.SignOutUseCase
import com.example.planmy.domain.usecase.SignUpUseCase
import com.example.planmy.presentation.app.AppViewModel
import com.example.planmy.presentation.auth.AuthViewModel
import com.example.planmy.presentation.events.EventDetailsViewModel
import com.example.planmy.presentation.events.MyEventsViewModel
import com.example.planmy.presentation.explore.ExploreViewModel
import com.example.planmy.presentation.messages.MessagesViewModel
import com.example.planmy.presentation.plan.PlanEventViewModel
import com.example.planmy.presentation.profile.ProfileViewModel
import com.example.planmy.presentation.provider.ProviderDetailsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val dataModule = module {
    single { SessionStore(TokenStore()) }
    single { PlanMyApi(tokenStore = get<SessionStore>()) }
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class
    singleOf(::EventRepositoryImpl) bind EventRepository::class
    singleOf(::ProviderRepositoryImpl) bind ProviderRepository::class
    singleOf(::ConversationRepositoryImpl) bind ConversationRepository::class
    // Prototype stand-in until the backend has message routes.
    single<MessageRepository> { LocalMessageRepository() }
}

val domainModule = module {
    singleOf(::PlanningSession)
    factoryOf(::ObserveSignedInUseCase)
    factoryOf(::ObserveCurrentUserUseCase)
    factoryOf(::SignInUseCase)
    factoryOf(::SignUpUseCase)
    factoryOf(::SignOutUseCase)
    factoryOf(::RefreshProfileUseCase)
    factoryOf(::ClearUserDataUseCase)
    factoryOf(::ObserveEventsUseCase)
    factoryOf(::ObserveEventsLoadingUseCase)
    factoryOf(::ObserveEventUseCase)
    factoryOf(::RefreshEventsUseCase)
    factoryOf(::RefreshEventUseCase)
    factoryOf(::SaveEventUseCase)
    factoryOf(::DeleteEventUseCase)
    factoryOf(::ObserveActiveEventUseCase)
    factoryOf(::SelectActiveEventUseCase)
    factoryOf(::ObserveProvidersUseCase)
    factoryOf(::ObserveProvidersLoadingUseCase)
    factoryOf(::RefreshProvidersUseCase)
    factoryOf(::GetProviderUseCase)
    factoryOf(::GetServiceCategoriesUseCase)
    factoryOf(::FilterProvidersUseCase)
    factoryOf(::BookServiceUseCase)
    factoryOf(::ObserveConversationsUseCase)
    factoryOf(::ObserveConversationsLoadingUseCase)
    factoryOf(::RefreshConversationsUseCase)
    factoryOf(::FindConversationUseCase)
    factoryOf(::ObserveMessagesUseCase)
    factoryOf(::SendMessageUseCase)
    factoryOf(::ObserveProfileSummaryUseCase)
}

val presentationModule = module {
    viewModelOf(::AppViewModel)
    viewModelOf(::AuthViewModel)
    viewModelOf(::ExploreViewModel)
    viewModelOf(::MyEventsViewModel)
    viewModelOf(::MessagesViewModel)
    viewModelOf(::ProfileViewModel)
    viewModel { (eventId: Long?) -> PlanEventViewModel(eventId, get(), get(), get()) }
    viewModel { (providerId: Long) -> ProviderDetailsViewModel(providerId, get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { (eventId: Long) -> EventDetailsViewModel(eventId, get(), get(), get()) }
}

val appModule = module {
    includes(dataModule, domainModule, presentationModule)
}
