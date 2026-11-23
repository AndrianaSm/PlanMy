package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors

@Composable
fun InitialsAvatar(initials: String, size: Dp) {
    Box(Modifier.size(size).clip(CircleShape).background(PlanMyColors.SoftLavender), contentAlignment = Alignment.Center) {
        Text(initials, style = TextStyle(fontSize = (size.value * 0.34f).sp, fontWeight = FontWeight.SemiBold, color = PlanMyColors.Lavender))
    }
}

@Preview
@Composable
private fun InitialsAvatarPreview() = PreviewSurface { InitialsAvatar(PreviewData.user.initials.orEmpty(), 68.dp) }
