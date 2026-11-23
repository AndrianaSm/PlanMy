package com.example.planmy.presentation.profile.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.EventStatus
import com.example.planmy.domain.model.localDate
import com.example.planmy.presentation.common.composables.Photo
import com.example.planmy.presentation.common.composables.PhotoKind
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.composables.Tag
import com.example.planmy.presentation.common.composables.TagTone
import com.example.planmy.presentation.common.label
import com.example.planmy.presentation.common.medium
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyType

@Composable
fun NextEventCard(event: Event, onClick: () -> Unit) {
    PmCard(corner = 22.dp, onClick = onClick) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Photo(event.bookings.firstOrNull()?.imageUrl, Modifier.width(85.dp).height(92.dp), 12.dp, PhotoKind.Event)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(event.name, style = PlanMyType.Body.copy(fontWeight = PlanMyType.Label.fontWeight), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(listOfNotNull(event.localDate()?.medium(), event.location.substringBefore(",")).joinToString(" · "), style = PlanMyType.Meta)
                Tag(event.status.label(), if (event.status == EventStatus.PLANNING) TagTone.Orange else TagTone.Lavender)
            }
        }
    }
}

@Preview
@Composable
private fun NextEventCardPreview() = PreviewSurface { NextEventCard(PreviewData.event) {} }
