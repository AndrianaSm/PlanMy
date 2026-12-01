package com.example.planmy.presentation.events

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.composables.ButtonKind
import com.example.planmy.presentation.common.composables.EmptyState
import com.example.planmy.presentation.common.composables.LoadingList
import com.example.planmy.presentation.common.composables.PmButton
import com.example.planmy.presentation.common.composables.ScreenHeader
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.theme.PlanMyTheme
import com.example.planmy.presentation.events.composables.EventCard
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.action_plan_new_event
import planmy.shared.generated.resources.events_empty_body
import planmy.shared.generated.resources.events_empty_title
import planmy.shared.generated.resources.events_title
import planmy.shared.generated.resources.ic_plus

@Composable
fun MyEventsScreen(viewModel: MyEventsViewModel, onEvent: (Long) -> Unit, onPlanEvent: () -> Unit, topBar: @Composable () -> Unit = {}) {
    val state by viewModel.state.collectAsState()
    MyEventsContent(state, onEvent, onPlanEvent, topBar)
}

@Composable
private fun MyEventsContent(state: MyEventsState, onEvent: (Long) -> Unit, onPlanEvent: () -> Unit, topBar: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            topBar()
            ScreenHeader(stringResource(Res.string.events_title))
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 6.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                if (state.isLoading) LoadingList(count = 2, photoHeight = 120.dp, lines = 2)
                else if (state.events.isEmpty()) EmptyState(stringResource(Res.string.events_empty_title), stringResource(Res.string.events_empty_body))
                state.events.forEach { event -> EventCard(event) { onEvent(event.id) } }
            }
        }
        PmButton(
            stringResource(Res.string.action_plan_new_event),
            onPlanEvent,
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 16.dp),
            kind = ButtonKind.Soft,
            trailingIcon = Res.drawable.ic_plus,
        )
    }
}

@Preview
@Composable
private fun MyEventsContentPreview() = PlanMyTheme { MyEventsContent(MyEventsState(listOf(PreviewData.event, PreviewData.emptyEvent)), {}, {}, {}) }

@Preview
@Composable
private fun MyEventsLoadingPreview() = PlanMyTheme { MyEventsContent(MyEventsState(isLoading = true), {}, {}, {}) }
