package com.example.planmy.presentation.auth.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.auth_switch_to_login
import planmy.shared.generated.resources.auth_switch_to_signup

@Composable
fun AuthModeSwitch(isSignUp: Boolean, onToggle: () -> Unit) {
    Text(
        stringResource(if (isSignUp) Res.string.auth_switch_to_login else Res.string.auth_switch_to_signup),
        style = PlanMyType.Link.copy(fontSize = PlanMyType.Body.fontSize),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(vertical = 8.dp),
        textAlign = TextAlign.Center,
    )
}

@Preview
@Composable
private fun AuthModeSwitchPreview() = PreviewSurface { AuthModeSwitch(isSignUp = false) {} }
