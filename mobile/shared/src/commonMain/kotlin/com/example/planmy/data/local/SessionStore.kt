package com.example.planmy.data.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Persists the access token and publishes whether one exists; PlanMyApi clears it on a 401. */
class SessionStore(private val tokens: TokenStorage) : TokenStorage {
    private val _isSignedIn = MutableStateFlow(tokens.read() != null)
    val isSignedIn: StateFlow<Boolean> = _isSignedIn.asStateFlow()

    override fun read(): String? = tokens.read()

    override fun write(token: String) {
        tokens.write(token)
        _isSignedIn.value = true
    }

    override fun clear() {
        tokens.clear()
        _isSignedIn.value = false
    }
}
