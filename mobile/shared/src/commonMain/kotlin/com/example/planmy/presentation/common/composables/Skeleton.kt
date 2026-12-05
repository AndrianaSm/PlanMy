package com.example.planmy.presentation.common.composables

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.loading

/** A softly pulsing block shown where content is still loading. */
@Composable
fun Skeleton(modifier: Modifier, corner: Dp = 8.dp) {
    val alpha by rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "skeleton-alpha",
    )
    Box(modifier.graphicsLayer { this.alpha = alpha }.clip(RoundedCornerShape(corner)).background(PlanMyColors.Line))
}

/** Card-shaped placeholder: an optional photo, a title line and [lines] shorter lines. */
@Composable
fun SkeletonCard(photoHeight: Dp? = null, lines: Int = 1) {
    PmCard(corner = 22.dp, padding = 14.dp, spacing = 10.dp) {
        if (photoHeight != null) Skeleton(Modifier.fillMaxWidth().height(photoHeight), corner = 16.dp)
        Skeleton(Modifier.fillMaxWidth(0.6f).height(16.dp))
        repeat(lines) { i -> Skeleton(Modifier.fillMaxWidth(if (i % 2 == 0) 0.85f else 0.45f).height(11.dp)) }
    }
}

/** Placeholder list in the shape of the cards that will replace it. */
@Composable
fun LoadingList(count: Int = 3, photoHeight: Dp? = null, lines: Int = 1) {
    val description = stringResource(Res.string.loading)
    Column(Modifier.semantics { contentDescription = description }, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        repeat(count) { SkeletonCard(photoHeight, lines) }
    }
}

/** Placeholder for a details page: a large photo and two cards. */
@Composable
fun LoadingDetails() {
    val description = stringResource(Res.string.loading)
    Column(Modifier.semantics { contentDescription = description }, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Skeleton(Modifier.fillMaxWidth().height(224.dp), corner = 22.dp)
        SkeletonCard(lines = 3)
        SkeletonCard(lines = 2)
    }
}

@Preview
@Composable
private fun SkeletonPreview() = PreviewSurface {
    LoadingList(count = 2, photoHeight = 150.dp, lines = 2)
}

@Preview
@Composable
private fun LoadingDetailsPreview() = PreviewSurface { LoadingDetails() }
