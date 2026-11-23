package com.example.planmy.presentation.auth.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.auth.AuthEvent
import com.example.planmy.presentation.auth.AuthState
import com.example.planmy.presentation.common.composables.FieldLabel
import com.example.planmy.presentation.common.composables.InputBox
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.auth_field_email
import planmy.shared.generated.resources.auth_field_name
import planmy.shared.generated.resources.auth_field_password
import planmy.shared.generated.resources.auth_field_password_confirmation
import planmy.shared.generated.resources.auth_hint_email
import planmy.shared.generated.resources.auth_hint_name
import planmy.shared.generated.resources.auth_hint_password
import planmy.shared.generated.resources.auth_hint_password_confirmation

@Composable
fun AuthForm(state: AuthState, onEvent: (AuthEvent) -> Unit) {
    PmCard(padding = 16.dp, spacing = 12.dp, border = BorderStroke(1.dp, PlanMyColors.Line)) {
        if (state.isSignUp) {
            FieldLabel(stringResource(Res.string.auth_field_name))
            InputBox(state.name, { onEvent(AuthEvent.NameChanged(it)) }, placeholder = stringResource(Res.string.auth_hint_name))
        }
        FieldLabel(stringResource(Res.string.auth_field_email))
        InputBox(
            state.email, { onEvent(AuthEvent.EmailChanged(it)) },
            placeholder = stringResource(Res.string.auth_hint_email), keyboardType = KeyboardType.Email,
        )
        FieldLabel(stringResource(Res.string.auth_field_password))
        InputBox(
            state.password, { onEvent(AuthEvent.PasswordChanged(it)) },
            placeholder = stringResource(Res.string.auth_hint_password), keyboardType = KeyboardType.Password, password = true,
        )
        if (state.isSignUp) {
            FieldLabel(stringResource(Res.string.auth_field_password_confirmation))
            InputBox(
                state.passwordConfirmation, { onEvent(AuthEvent.PasswordConfirmationChanged(it)) },
                placeholder = stringResource(Res.string.auth_hint_password_confirmation), keyboardType = KeyboardType.Password, password = true,
            )
        }
    }
}

@Preview
@Composable
private fun AuthFormPreview() = PreviewSurface { AuthForm(AuthState(isSignUp = true, name = PreviewData.user.name)) {} }
