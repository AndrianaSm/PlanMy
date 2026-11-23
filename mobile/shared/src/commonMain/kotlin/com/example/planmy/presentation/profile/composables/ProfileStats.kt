package com.example.planmy.presentation.profile.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.ProfileSummary
import com.example.planmy.presentation.common.label
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.pluralStringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.profile_stat_bookings
import planmy.shared.generated.resources.profile_stat_upcoming

@Composable
fun ProfileStats(summary: ProfileSummary) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard(summary.upcomingEvents, pluralStringResource(Res.plurals.profile_stat_upcoming, summary.upcomingEvents), Modifier.weight(1f))
        StatCard(summary.bookings, pluralStringResource(Res.plurals.profile_stat_bookings, summary.bookings), Modifier.weight(1f))
    }
}

@Composable
private fun StatCard(value: Int, label: String, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(22.dp)).background(PlanMyColors.PaleLavender).padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(value.toString(), style = PlanMyType.Section.copy(color = PlanMyColors.Lavender))
        Text(label, style = PlanMyType.Caption)
    }
}

@Preview
@Composable
private fun ProfileStatsPreview() = PreviewSurface { ProfileStats(PreviewData.summary) }
