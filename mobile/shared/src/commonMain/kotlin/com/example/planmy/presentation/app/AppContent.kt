package com.example.planmy.presentation.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.app.composables.SplashScreen
import com.example.planmy.presentation.auth.AuthScreen
import com.example.planmy.presentation.common.UiText
import com.example.planmy.presentation.common.resolve
import com.example.planmy.presentation.common.composables.BottomNavigation
import com.example.planmy.presentation.common.composables.BrandTopBar
import com.example.planmy.presentation.common.composables.Tab
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import com.example.planmy.presentation.events.EventDetailsScreen
import com.example.planmy.presentation.events.MyEventsScreen
import com.example.planmy.presentation.explore.ExploreScreen
import com.example.planmy.presentation.messages.MessagesScreen
import com.example.planmy.presentation.plan.PlanEventScreen
import com.example.planmy.presentation.profile.ProfileScreen
import com.example.planmy.presentation.provider.ProviderDetailsScreen
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private sealed interface Route {
    data class Root(val tab: Tab) : Route
    data class ProviderDetails(val id: Long) : Route
    data class EventDetails(val id: Long) : Route
    data class EditEvent(val id: Long) : Route
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppContent() {
    val appViewModel: AppViewModel = koinViewModel()
    val state by appViewModel.state.collectAsState()
    var stack by remember { mutableStateOf(listOf<Route>(Route.Root(Tab.Home))) }
    var messagesConversationId by remember { mutableStateOf<Long?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (UiText) -> Unit = { text -> scope.launch { snackbar.showSnackbar(text.resolve()) } }

    fun go(tab: Tab) { stack = listOf(Route.Root(tab)) }
    fun push(route: Route) { stack = stack + route }
    fun pop() { if (stack.size > 1) stack = stack.dropLast(1) else if (stack.first() != Route.Root(Tab.Home)) go(Tab.Home) }

    LaunchedEffect(appViewModel) {
        appViewModel.effects.collect { effect ->
            when (effect) {
                is AppEffect.ShowMessage -> showMessage(effect.text)
            }
        }
    }
    LaunchedEffect(state.isSignedIn) {
        if (!state.isSignedIn) go(Tab.Home)
    }

    BackHandler(enabled = state.isSignedIn && (stack.size > 1 || stack.first() != Route.Root(Tab.Home))) { pop() }

    Box(Modifier.fillMaxSize().background(PlanMyColors.Cream)) {
        when {
            !state.isSignedIn -> AuthScreen(koinViewModel(), showMessage)
            state.showSplash -> SplashScreen()
            else -> {
                val route = stack.last()
                val tab = (stack.first() as Route.Root).tab
                val brandBar: @Composable () -> Unit = { BrandTopBar(state.user?.initials) { go(Tab.Profile) } }
                Column(Modifier.fillMaxSize().statusBarsPadding()) {
                    Box(Modifier.weight(1f).imePadding()) {
                        when (route) {
                            is Route.Root -> when (route.tab) {
                                Tab.Home -> PlanEventScreen(
                                    viewModel = koinViewModel(key = "plan-new") { parametersOf(null) },
                                    onCreated = { go(Tab.Explore) },
                                    onSaved = {},
                                    onDeleted = {},
                                    onMessage = showMessage,
                                    onBack = null,
                                    topBar = brandBar,
                                )
                                Tab.Explore -> ExploreScreen(
                                    viewModel = koinViewModel(),
                                    onProvider = { push(Route.ProviderDetails(it)) },
                                    onPlanEvent = { go(Tab.Home) },
                                    topBar = brandBar,
                                )
                                Tab.Events -> MyEventsScreen(
                                    viewModel = koinViewModel(),
                                    onEvent = { push(Route.EventDetails(it)) },
                                    onPlanEvent = { go(Tab.Home) },
                                    topBar = brandBar,
                                )
                                Tab.Messages -> MessagesScreen(
                                    viewModel = koinViewModel(),
                                    initialConversationId = messagesConversationId,
                                    onExplore = { go(Tab.Explore) },
                                    topBar = brandBar,
                                )
                                Tab.Profile -> ProfileScreen(
                                    viewModel = koinViewModel(),
                                    onEvents = { go(Tab.Events) },
                                    onEvent = { push(Route.EventDetails(it)) },
                                    onPlanEvent = { go(Tab.Home) },
                                    topBar = { BrandTopBar(initials = null) {} },
                                )
                            }
                            is Route.ProviderDetails -> ProviderDetailsScreen(
                                viewModel = koinViewModel(key = "provider-${route.id}") { parametersOf(route.id) },
                                onBack = ::pop,
                                onServiceAdded = { push(Route.EventDetails(it)) },
                                onOpenConversation = { id ->
                                    messagesConversationId = id
                                    go(Tab.Messages)
                                },
                                onViewEvent = { push(Route.EventDetails(it)) },
                                onPlanEvent = { go(Tab.Home) },
                                onMessage = showMessage,
                            )
                            is Route.EventDetails -> EventDetailsScreen(
                                viewModel = koinViewModel(key = "event-${route.id}") { parametersOf(route.id) },
                                onBack = ::pop,
                                onEdit = { push(Route.EditEvent(it)) },
                                onOpenExplore = { go(Tab.Explore) },
                                onMessage = showMessage,
                            )
                            is Route.EditEvent -> PlanEventScreen(
                                viewModel = koinViewModel(key = "plan-${route.id}") { parametersOf(route.id) },
                                onCreated = {},
                                onSaved = ::pop,
                                onDeleted = { go(Tab.Events) },
                                onMessage = showMessage,
                                onBack = ::pop,
                            )
                        }
                    }
                    BottomNavigation(tab) { selected ->
                        if (selected == Tab.Messages) messagesConversationId = null
                        go(selected)
                    }
                }
            }
        }

        if (state.isRefreshing && !state.showSplash) {
            LinearProgressIndicator(
                Modifier.fillMaxWidth().height(2.dp).statusBarsPadding().align(Alignment.TopCenter),
                color = PlanMyColors.Orange,
                trackColor = PlanMyColors.SoftLavender,
            )
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp))
    }
}
