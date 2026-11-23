package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import coil3.compose.AsyncImage
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import org.jetbrains.compose.resources.DrawableResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.ic_calendar_heart
import planmy.shared.generated.resources.ic_sparkles

/** What a photo shows; picks the icon drawn while there is no image. */
enum class PhotoKind(val icon: DrawableResource) {
    Event(Res.drawable.ic_calendar_heart),
    Provider(Res.drawable.ic_sparkles),
}

/**
 * Remote photo over a neutral placeholder. The placeholder shows while loading, when the
 * image fails, and when there is no URL (events have no image field in the API).
 */
@Composable
fun Photo(url: String?, modifier: Modifier, corner: Dp, kind: PhotoKind) {
    BoxWithConstraints(
        modifier.clip(RoundedCornerShape(corner)).background(PlanMyColors.SoftLavender),
        contentAlignment = Alignment.Center,
    ) {
        PmIcon(kind.icon, (min(maxWidth, maxHeight) * 0.35f).coerceIn(16.dp, 40.dp), PlanMyColors.LavenderIcon)
        if (!url.isNullOrBlank()) {
            AsyncImage(model = url, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

@Preview
@Composable
private fun PhotoPreview() = PreviewSurface {
    Photo(null, Modifier.fillMaxWidth().height(150.dp), 22.dp, PhotoKind.Provider)
    Row { Photo(null, Modifier.width(60.dp).height(68.dp), 12.dp, PhotoKind.Event) }
    Photo(null, Modifier.size(44.dp), 12.dp, PhotoKind.Provider)
}
