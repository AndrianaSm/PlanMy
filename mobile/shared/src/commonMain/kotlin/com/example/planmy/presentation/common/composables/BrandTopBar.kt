package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface

/** App bar on top-level tabs: wordmark on the left, the user's initials on the right. */
@Composable
fun BrandTopBar(initials: String?, onProfile: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 24.dp, top = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandWordmark(34.dp)
        if (!initials.isNullOrBlank()) {
            Box(Modifier.clip(CircleShape).clickable(onClick = onProfile)) { InitialsAvatar(initials, 38.dp) }
        }
    }
}

@Preview
@Composable
private fun BrandTopBarPreview() = PreviewSurface { BrandTopBar(PreviewData.user.initials) {} }
