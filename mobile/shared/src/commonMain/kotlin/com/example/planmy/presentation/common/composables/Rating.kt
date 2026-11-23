package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.rating_reviews
import planmy.shared.generated.resources.ic_star

@Composable
fun Rating(rating: Double?, reviews: Int?) {
    if (rating == null) return
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        PmIcon(Res.drawable.ic_star, 13.dp, PlanMyColors.Orange)
        Text(((rating * 10).toInt() / 10.0).toString(), style = PlanMyType.Label)
        if (reviews != null) Text(stringResource(Res.string.rating_reviews, reviews), style = PlanMyType.Meta)
    }
}

@Preview
@Composable
private fun RatingPreview() = PreviewSurface { Rating(PreviewData.provider.rating, PreviewData.provider.reviewCount) }
