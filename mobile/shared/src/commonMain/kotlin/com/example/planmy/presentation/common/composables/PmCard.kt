package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType

@Composable
fun PmCard(
    modifier: Modifier = Modifier,
    color: Color = PlanMyColors.Paper,
    corner: Dp = 16.dp,
    padding: Dp = 0.dp,
    border: BorderStroke? = null,
    onClick: (() -> Unit)? = null,
    spacing: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(corner)
    Column(
        modifier.fillMaxWidth().clip(shape).background(color)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}

@Preview
@Composable
private fun PmCardPreview() = PreviewSurface {
    PmCard(padding = 18.dp, spacing = 8.dp) {
        Text(PreviewData.provider.name, style = PlanMyType.CardTitle)
        Text(PreviewData.provider.description.orEmpty(), style = PlanMyType.BodyMuted)
    }
}
