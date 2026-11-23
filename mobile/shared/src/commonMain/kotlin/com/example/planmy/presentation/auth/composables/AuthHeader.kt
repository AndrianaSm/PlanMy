package com.example.planmy.presentation.auth.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.app_name
import planmy.shared.generated.resources.auth_subtitle_login
import planmy.shared.generated.resources.auth_subtitle_signup
import planmy.shared.generated.resources.auth_title_login
import planmy.shared.generated.resources.auth_title_signup
import planmy.shared.generated.resources.planmy_logo

@Composable
fun ColumnScope.AuthHeader(isSignUp: Boolean) {
    // The logo is raster artwork on its own cream background, so it is framed as a rounded tile.
    Image(
        painter = painterResource(Res.drawable.planmy_logo),
        contentDescription = stringResource(Res.string.app_name),
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .fillMaxWidth(0.55f)
            .widthIn(max = 240.dp)
            .aspectRatio(640f / 593f)
            .clip(RoundedCornerShape(22.dp)),
    )
    Spacer(Modifier.height(4.dp))
    Text(stringResource(if (isSignUp) Res.string.auth_title_signup else Res.string.auth_title_login), style = PlanMyType.Title)
    Text(stringResource(if (isSignUp) Res.string.auth_subtitle_signup else Res.string.auth_subtitle_login), style = PlanMyType.BodyMuted)
}

@Preview
@Composable
private fun AuthHeaderPreview() = PreviewSurface { AuthHeader(isSignUp = false) }
