package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.EventStatus
import com.example.planmy.presentation.common.label
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import com.example.planmy.presentation.common.titleCase
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.explore_category_all

enum class TagTone { Lavender, Sand, Sage, Orange }

@Composable
fun Tag(text: String, tone: TagTone = TagTone.Lavender, onClick: (() -> Unit)? = null) {
    val (background, content) = when (tone) {
        TagTone.Lavender -> PlanMyColors.PaleLavender to PlanMyColors.Lavender
        TagTone.Sand -> PlanMyColors.Sand to PlanMyColors.Muted
        TagTone.Sage -> PlanMyColors.SoftSage to PlanMyColors.Sage
        TagTone.Orange -> PlanMyColors.SoftOrange to PlanMyColors.OrangeText
    }
    Box(
        Modifier.clip(RoundedCornerShape(9.dp)).background(background)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) { Text(text, style = PlanMyType.Tag.copy(color = content), maxLines = 1) }
}

@Preview
@Composable
private fun TagPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Tag(stringResource(Res.string.explore_category_all))
        Tag(PreviewData.provider.category.titleCase(), TagTone.Sand)
        Tag(EventStatus.CONFIRMED.label(), TagTone.Sage)
        Tag(EventStatus.PLANNING.label(), TagTone.Orange)
    }
}
