package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewSurface
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.app_name
import planmy.shared.generated.resources.planmy_wordmark

/** "PlanMy" wordmark only, for app bars and footers. */
@Composable
fun BrandWordmark(height: Dp, modifier: Modifier = Modifier) {
    Image(
        painterResource(Res.drawable.planmy_wordmark),
        contentDescription = stringResource(Res.string.app_name),
        modifier = modifier.height(height).aspectRatio(640f / 241f),
        contentScale = ContentScale.Fit,
    )
}

@Preview
@Composable
private fun BrandWordmarkPreview() = PreviewSurface { BrandWordmark(34.dp) }
