package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.app_name
import planmy.shared.generated.resources.planmy_logo

// The logo files are raster artwork on warm cream, not transparent: they sit on PlanMyColors.Cream or a cream tile.

/** Full logo (puzzle pieces + wordmark). */
@Composable
fun BrandLogo(width: Dp, modifier: Modifier = Modifier) {
    Image(
        painterResource(Res.drawable.planmy_logo),
        contentDescription = stringResource(Res.string.app_name),
        modifier = modifier.width(width).aspectRatio(640f / 593f),
        contentScale = ContentScale.Fit,
    )
}

@Preview
@Composable
private fun BrandLogoPreview() = PreviewSurface { BrandLogo(200.dp) }
