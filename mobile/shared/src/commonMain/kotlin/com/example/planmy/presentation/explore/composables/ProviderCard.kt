package com.example.planmy.presentation.explore.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Provider
import com.example.planmy.presentation.common.composables.Photo
import com.example.planmy.presentation.common.composables.PhotoKind
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.composables.Rating
import com.example.planmy.presentation.common.metaLine
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.priceLabel
import com.example.planmy.presentation.common.theme.PlanMyType

@Composable
fun ProviderCard(provider: Provider, onClick: () -> Unit) {
    PmCard(padding = 10.dp, spacing = 12.dp, onClick = onClick) {
        Photo(provider.imageUrl, Modifier.fillMaxWidth().height(150.dp), 22.dp, PhotoKind.Provider)
        Column(Modifier.padding(start = 6.dp, end = 6.dp, bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(provider.metaLine(), style = PlanMyType.Caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(provider.name, style = PlanMyType.CardTitle, modifier = Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Rating(provider.rating, provider.reviewCount)
            }
            Text(provider.priceLabel(), style = PlanMyType.Body.copy(fontWeight = PlanMyType.Label.fontWeight))
        }
    }
}

@Preview
@Composable
private fun ProviderCardPreview() = PreviewSurface { ProviderCard(PreviewData.provider) {} }
