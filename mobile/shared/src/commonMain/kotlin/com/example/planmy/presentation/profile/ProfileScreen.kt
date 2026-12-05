package com.example.planmy.presentation.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.planmy.presentation.common.composables.ButtonKind
import com.example.planmy.presentation.common.composables.PmButton
import com.example.planmy.presentation.common.composables.SkeletonCard
import com.example.planmy.presentation.common.composables.ScreenScaffold
import com.example.planmy.presentation.common.composables.SectionHeading
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.theme.PlanMyTheme
import com.example.planmy.presentation.profile.composables.BrandFooter
import com.example.planmy.presentation.profile.composables.NextEventCard
import com.example.planmy.presentation.profile.composables.ProfileHeaderCard
import com.example.planmy.presentation.profile.composables.ProfileMenu
import com.example.planmy.presentation.profile.composables.ProfileStats
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.action_plan_new_event
import planmy.shared.generated.resources.ic_plus
import planmy.shared.generated.resources.profile_all_events
import planmy.shared.generated.resources.profile_next_event
import planmy.shared.generated.resources.profile_title

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onEvents: () -> Unit,
    onEvent: (Long) -> Unit,
    onPlanEvent: () -> Unit,
    topBar: @Composable () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    ProfileContent(state, { viewModel.onEvent(ProfileEvent.SignOut) }, onEvents, onEvent, onPlanEvent, topBar)
}

@Composable
private fun ProfileContent(
    state: ProfileState,
    onLogout: () -> Unit,
    onEvents: () -> Unit,
    onEvent: (Long) -> Unit,
    onPlanEvent: () -> Unit,
    topBar: @Composable () -> Unit,
) {
    val summary = state.summary
    val next = summary.nextEvent
    ScreenScaffold(title = stringResource(Res.string.profile_title), topBar = topBar) {
        ProfileHeaderCard(state.user)
        if (state.isLoading) {
            SkeletonCard(lines = 2)
        } else {
            ProfileStats(summary)
        }
        if (next != null) {
            SectionHeading(stringResource(Res.string.profile_next_event), stringResource(Res.string.profile_all_events), onEvents)
            NextEventCard(next) { onEvent(next.id) }
        }
        ProfileMenu(summary, onEvents, onLogout, isSigningOut = state.isSigningOut)
        PmButton(stringResource(Res.string.action_plan_new_event), onPlanEvent, kind = ButtonKind.Soft, trailingIcon = Res.drawable.ic_plus)
        BrandFooter()
    }
}

@Preview
@Composable
private fun ProfileContentPreview() = PlanMyTheme { ProfileContent(ProfileState(PreviewData.user, PreviewData.summary), {}, {}, {}, {}, {}) }
