package com.example.planmy.presentation.explore

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.planmy.presentation.common.composables.EmptyState
import com.example.planmy.presentation.common.composables.InputBox
import com.example.planmy.presentation.common.composables.LoadingList
import com.example.planmy.presentation.common.composables.ScreenScaffold
import com.example.planmy.presentation.common.composables.SectionHeading
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.theme.PlanMyTheme
import com.example.planmy.presentation.common.theme.PlanMyType
import com.example.planmy.presentation.explore.composables.ActiveEventSummary
import com.example.planmy.presentation.explore.composables.CategoryFilters
import com.example.planmy.presentation.explore.composables.ProviderCard
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.action_plan_event
import planmy.shared.generated.resources.explore_curated_for
import planmy.shared.generated.resources.explore_empty_body
import planmy.shared.generated.resources.explore_empty_title
import planmy.shared.generated.resources.explore_matches
import planmy.shared.generated.resources.explore_no_matches_body
import planmy.shared.generated.resources.explore_no_matches_title
import planmy.shared.generated.resources.explore_plan_body
import planmy.shared.generated.resources.explore_plan_title
import planmy.shared.generated.resources.explore_recommended
import planmy.shared.generated.resources.explore_search_hint
import planmy.shared.generated.resources.explore_title
import planmy.shared.generated.resources.ic_search

@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel,
    onProvider: (Long) -> Unit,
    onPlanEvent: () -> Unit,
    topBar: @Composable () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    ExploreContent(state, viewModel::onEvent, onProvider, onPlanEvent, topBar)
}

@Composable
private fun ExploreContent(
    state: ExploreState,
    onEvent: (ExploreEvent) -> Unit,
    onProvider: (Long) -> Unit,
    onPlanEvent: () -> Unit,
    topBar: @Composable () -> Unit,
) {
    val activeEvent = state.activeEvent
    ScreenScaffold(
        title = stringResource(Res.string.explore_title),
        subtitle = activeEvent?.let { stringResource(Res.string.explore_curated_for, it.name) },
        topBar = topBar,
    ) {
        if (activeEvent != null) ActiveEventSummary(activeEvent)
        InputBox(
            value = state.query,
            onValueChange = { onEvent(ExploreEvent.QueryChanged(it)) },
            placeholder = stringResource(Res.string.explore_search_hint),
            leadingIcon = Res.drawable.ic_search,
            corner = 100.dp,
            height = 48.dp,
            textStyle = PlanMyType.Body.copy(fontSize = 13.sp),
        )
        CategoryFilters(state.categories, state.selectedCategory) { onEvent(ExploreEvent.CategorySelected(it)) }
        SectionHeading(
            stringResource(Res.string.explore_recommended),
            if (state.isLoading) null else pluralStringResource(Res.plurals.explore_matches, state.providers.size, state.providers.size),
        )
        if (state.isLoading) {
            LoadingList(count = 3, photoHeight = 150.dp, lines = 2)
        } else if (state.providers.isEmpty()) {
            if (state.allProvidersCount == 0) EmptyState(stringResource(Res.string.explore_empty_title), stringResource(Res.string.explore_empty_body))
            else EmptyState(stringResource(Res.string.explore_no_matches_title), stringResource(Res.string.explore_no_matches_body))
        }
        state.providers.forEach { provider -> ProviderCard(provider) { onProvider(provider.id) } }
        if (activeEvent == null) {
            EmptyState(
                stringResource(Res.string.explore_plan_title),
                stringResource(Res.string.explore_plan_body),
                stringResource(Res.string.action_plan_event),
                onPlanEvent,
            )
        }
    }
}

@Preview
@Composable
private fun ExploreContentPreview() = PlanMyTheme {
    val state = ExploreState(
        categories = PreviewData.categories,
        selectedCategory = PreviewData.categories.first(),
        allProvidersCount = PreviewData.providers.size,
        providers = PreviewData.providers,
        activeEvent = PreviewData.event,
    )
    ExploreContent(state, {}, {}, {}, {})
}

@Preview
@Composable
private fun ExploreLoadingPreview() = PlanMyTheme {
    ExploreContent(ExploreState(isLoading = true), {}, {}, {}, {})
}
