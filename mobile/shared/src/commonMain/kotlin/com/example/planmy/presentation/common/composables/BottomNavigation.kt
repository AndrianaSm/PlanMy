package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.ic_calendar_heart
import planmy.shared.generated.resources.ic_compass
import planmy.shared.generated.resources.ic_house
import planmy.shared.generated.resources.ic_message_circle
import planmy.shared.generated.resources.ic_user_round
import planmy.shared.generated.resources.tab_events
import planmy.shared.generated.resources.tab_explore
import planmy.shared.generated.resources.tab_home
import planmy.shared.generated.resources.tab_messages
import planmy.shared.generated.resources.tab_profile

enum class Tab(val label: StringResource, val icon: DrawableResource) {
    Home(Res.string.tab_home, Res.drawable.ic_house),
    Explore(Res.string.tab_explore, Res.drawable.ic_compass),
    Events(Res.string.tab_events, Res.drawable.ic_calendar_heart),
    Messages(Res.string.tab_messages, Res.drawable.ic_message_circle),
    Profile(Res.string.tab_profile, Res.drawable.ic_user_round),
}

@Composable
fun BottomNavigation(selected: Tab, onSelect: (Tab) -> Unit) {
    Column(Modifier.fillMaxWidth().background(PlanMyColors.Paper)) {
        Divider()
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 15.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Tab.entries.forEach { tab -> NavItem(tab, tab == selected) { onSelect(tab) } }
        }
    }
}

@Composable
private fun RowScope.NavItem(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.weight(1f)
            .clip(RoundedCornerShape(9.dp))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }) {
                onClick()
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier.width(44.dp).height(28.dp).clip(RoundedCornerShape(9.dp))
                .background(if (selected) PlanMyColors.SoftLavender else PlanMyColors.Paper),
            contentAlignment = Alignment.Center,
        ) {
            PmIcon(tab.icon, 20.dp, if (selected) PlanMyColors.Lavender else PlanMyColors.Muted)
        }
        Text(
            text = stringResource(tab.label),
            style = PlanMyType.Caption.copy(
                color = if (selected) PlanMyColors.Lavender else PlanMyColors.Muted,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            maxLines = 1,
        )
    }
}

@Preview
@Composable
private fun BottomNavigationPreview() = PreviewSurface { BottomNavigation(Tab.Explore) {} }
