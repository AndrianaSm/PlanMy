package com.example.planmy.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.auth.composables.AuthForm
import com.example.planmy.presentation.auth.composables.AuthHeader
import com.example.planmy.presentation.auth.composables.AuthModeSwitch
import com.example.planmy.presentation.common.UiText
import com.example.planmy.presentation.common.composables.dismissKeyboardOnTap
import com.example.planmy.presentation.common.composables.PmButton
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyTheme
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.auth_submit_login
import planmy.shared.generated.resources.auth_submit_signup
import planmy.shared.generated.resources.ic_arrow_right

@Composable
fun AuthScreen(viewModel: AuthViewModel, onMessage: (UiText) -> Unit) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is AuthEffect.ShowMessage -> onMessage(effect.text)
            }
        }
    }
    AuthContent(state, viewModel::onEvent)
}

@Composable
private fun AuthContent(state: AuthState, onEvent: (AuthEvent) -> Unit) {
    Column(
        Modifier.fillMaxSize().background(PlanMyColors.Cream).dismissKeyboardOnTap().statusBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        AuthHeader(state.isSignUp)
        AuthForm(state, onEvent)
        PmButton(
            text = stringResource(if (state.isSignUp) Res.string.auth_submit_signup else Res.string.auth_submit_login),
            trailingIcon = Res.drawable.ic_arrow_right,
            enabled = state.canSubmit,
            loading = state.isLoading,
            onClick = { onEvent(AuthEvent.Submit) },
        )
        AuthModeSwitch(state.isSignUp) { onEvent(AuthEvent.ModeToggled) }
    }
}

@Preview
@Composable
private fun AuthContentPreview() = PlanMyTheme { AuthContent(AuthState(email = PreviewData.user.email, password = "password")) {} }
