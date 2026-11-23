package com.example.planmy.presentation.auth

import com.example.planmy.presentation.common.UiText

data class AuthState(
    val isSignUp: Boolean = false,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isLoading: Boolean = false,
) {
    val canSubmit: Boolean
        get() = !isLoading && email.isNotBlank() && password.isNotBlank() && (!isSignUp || name.isNotBlank())
}

sealed interface AuthEvent {
    data class NameChanged(val value: String) : AuthEvent
    data class EmailChanged(val value: String) : AuthEvent
    data class PasswordChanged(val value: String) : AuthEvent
    data class PasswordConfirmationChanged(val value: String) : AuthEvent
    data object ModeToggled : AuthEvent
    data object Submit : AuthEvent
}

sealed interface AuthEffect {
    data class ShowMessage(val text: UiText) : AuthEffect
}
