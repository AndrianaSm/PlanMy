package com.example.planmy.presentation.provider.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Event
import com.example.planmy.domain.model.Provider
import com.example.planmy.presentation.common.composables.PmIcon
import com.example.planmy.presentation.common.composables.Rating
import com.example.planmy.presentation.common.composables.SectionHeading
import com.example.planmy.presentation.common.composables.Tag
import com.example.planmy.presentation.common.composables.TagTone
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import com.example.planmy.presentation.common.titleCase
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.ic_map_pin
import planmy.shared.generated.resources.provider_about
import planmy.shared.generated.resources.provider_about_venue
import planmy.shared.generated.resources.provider_fits_guests
import planmy.shared.generated.resources.provider_location_unknown
import planmy.shared.generated.resources.provider_up_to_guests

/** Location, rating, capacity tags and description. [fitsEvent] adds the "Fits N guests" tag. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProviderOverview(provider: Provider, fitsEvent: Event?) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                PmIcon(Res.drawable.ic_map_pin, 14.dp, PlanMyColors.Muted)
                Text(provider.location ?: stringResource(Res.string.provider_location_unknown), style = PlanMyType.Meta)
            }
            Rating(provider.rating, provider.reviewCount)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            provider.maxGuests?.let { Tag(pluralStringResource(Res.plurals.provider_up_to_guests, it, it), TagTone.Sand) }
            Tag(provider.category.titleCase(), TagTone.Sand)
            fitsEvent?.let { Tag(pluralStringResource(Res.plurals.provider_fits_guests, it.guests, it.guests), TagTone.Sage) }
        }
        val description = provider.description
        if (!description.isNullOrBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val isVenue = provider.category.contains("venue", ignoreCase = true)
                SectionHeading(stringResource(if (isVenue) Res.string.provider_about_venue else Res.string.provider_about))
                Text(description, style = PlanMyType.BodyMuted)
            }
        }
    }
}

@Preview
@Composable
private fun ProviderOverviewPreview() = PreviewSurface { ProviderOverview(PreviewData.provider, PreviewData.event) }
