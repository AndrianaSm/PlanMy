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
import org.jetbrains.compose.resources.painterResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.planmy_symbol

/** The three puzzle pieces (calendar, people, celebration). Decorative. */
@Composable
fun BrandSymbol(width: Dp, modifier: Modifier = Modifier) {
    Image(
        painterResource(Res.drawable.planmy_symbol),
        contentDescription = null,
        modifier = modifier.width(width).aspectRatio(480f / 298f),
        contentScale = ContentScale.Fit,
    )
}

@Preview
@Composable
private fun BrandSymbolPreview() = PreviewSurface { BrandSymbol(120.dp) }
