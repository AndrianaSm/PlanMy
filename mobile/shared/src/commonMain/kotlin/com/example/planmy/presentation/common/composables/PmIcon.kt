package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.ic_sparkles

@Composable
fun PmIcon(icon: DrawableResource, size: Dp, tint: Color = PlanMyColors.LavenderIcon, modifier: Modifier = Modifier, contentDescription: String? = null) {
    Icon(painterResource(icon), contentDescription = contentDescription, tint = tint, modifier = modifier.size(size))
}

@Preview
@Composable
private fun PmIconPreview() = PreviewSurface { PmIcon(Res.drawable.ic_sparkles, 24.dp) }
