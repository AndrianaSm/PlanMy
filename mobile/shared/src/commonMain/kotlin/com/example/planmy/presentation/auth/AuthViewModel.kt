package com.example.planmy.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planmy.core.mvi.setEffect
import com.example.planmy.core.mvi.setState
import com.example.planmy.domain.usecase.SignInUseCase
import com.example.planmy.domain.usecase.SignUpUseCase
import com.example.planmy.presentation.common.userMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val signIn: SignInUseCase,
    private val signUp: SignUpUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AuthState())
    val state = _state.asStateFlow()
    private val _effects = Channel<AuthEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: AuthEvent) {
        when (event) {
            is AuthEvent.NameChanged -> _state.setState { it.copy(name = event.value) }
            is AuthEvent.EmailChanged -> _state.setState { it.copy(email = event.value.trim()) }
            is AuthEvent.PasswordChanged -> _state.setState { it.copy(password = event.value) }
            is AuthEvent.PasswordConfirmationChanged -> _state.setState { it.copy(passwordConfirmation = event.value) }
            AuthEvent.ModeToggled -> _state.setState { it.copy(isSignUp = !it.isSignUp) }
            AuthEvent.Submit -> submit()
        }
    }

    /** On success the session flips to signed-in and the app shell switches screens. */
    private fun submit() {
        val current = _state.value
        if (!current.canSubmit) return
        _state.setState { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                if (current.isSignUp) signUp(current.name, current.email, current.password, current.passwordConfirmation)
                else signIn(current.email, current.password)
                _state.setState { AuthState() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.setState { it.copy(isLoading = false) }
                _effects.setEffect(AuthEffect.ShowMessage(e.userMessage()))
            }
        }
    }
}
