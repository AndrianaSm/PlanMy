package com.example.planmy.presentation.app.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.composables.BrandLogo
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyTheme
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.tagline

/** Shown while the signed-in user's profile loads on app start. */
@Composable
fun SplashScreen() {
    Column(
        Modifier.fillMaxSize().background(PlanMyColors.Cream).padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BrandLogo(220.dp)
        Text(stringResource(Res.string.tagline), style = PlanMyType.BodyMuted)
        LinearProgressIndicator(Modifier.width(120.dp).height(3.dp), color = PlanMyColors.Orange, trackColor = PlanMyColors.SoftLavender)
    }
}

@Preview
@Composable
private fun SplashScreenPreview() = PlanMyTheme { SplashScreen() }
