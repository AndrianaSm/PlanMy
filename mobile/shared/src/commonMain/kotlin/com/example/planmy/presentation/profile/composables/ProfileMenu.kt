package com.example.planmy.presentation.profile.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.planmy.domain.model.ProfileSummary
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.composables.PmIcon
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.ic_arrow_left
import planmy.shared.generated.resources.ic_calendar_heart
import planmy.shared.generated.resources.ic_chevron_right
import planmy.shared.generated.resources.ic_clipboard_check
import planmy.shared.generated.resources.profile_menu_bookings
import planmy.shared.generated.resources.profile_menu_confirmed
import planmy.shared.generated.resources.profile_menu_events
import planmy.shared.generated.resources.profile_menu_logout
import planmy.shared.generated.resources.profile_menu_upcoming

@Composable
fun ProfileMenu(summary: ProfileSummary, onEvents: () -> Unit, onLogout: () -> Unit, isSigningOut: Boolean = false) {
    PmCard(corner = 22.dp) {
        MenuItem(
            Res.drawable.ic_calendar_heart, stringResource(Res.string.profile_menu_events),
            stringResource(Res.string.profile_menu_upcoming, summary.upcomingEvents), onEvents,
        )
        MenuItem(
            Res.drawable.ic_clipboard_check, stringResource(Res.string.profile_menu_bookings),
            stringResource(Res.string.profile_menu_confirmed, summary.confirmedBookings), onEvents,
        )
        MenuItem(Res.drawable.ic_arrow_left, stringResource(Res.string.profile_menu_logout), null, onLogout, loading = isSigningOut)
    }
}

@Composable
private fun MenuItem(icon: DrawableResource, title: String, detail: String?, onClick: () -> Unit, loading: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().clickable(enabled = !loading, onClick = onClick).padding(horizontal = 16.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(12.dp)).background(PlanMyColors.PaleLavender), contentAlignment = Alignment.Center) {
            PmIcon(icon, 18.dp)
        }
        Text(title, style = PlanMyType.Body.copy(fontSize = 13.sp), modifier = Modifier.weight(1f))
        if (detail != null) Text(detail, style = PlanMyType.Meta)
        if (loading) CircularProgressIndicator(Modifier.size(15.dp), color = PlanMyColors.Muted, strokeWidth = 2.dp)
        else PmIcon(Res.drawable.ic_chevron_right, 15.dp, PlanMyColors.Muted)
    }
}

@Preview
@Composable
private fun ProfileMenuPreview() = PreviewSurface { ProfileMenu(PreviewData.summary, {}, {}) }
