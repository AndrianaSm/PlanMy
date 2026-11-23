package com.example.planmy.data.repository

import com.example.planmy.data.local.SessionStore
import com.example.planmy.data.network.PlanMyApi
import com.example.planmy.domain.model.User
import com.example.planmy.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepositoryImpl(private val api: PlanMyApi, private val session: SessionStore) : AuthRepository {
    private val _currentUser = MutableStateFlow<User?>(null)
    override val isSignedIn: StateFlow<Boolean> = session.isSignedIn
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    override suspend fun signIn(email: String, password: String): User =
        api.login(email, password).user.also { _currentUser.value = it }

    override suspend fun signUp(name: String, email: String, password: String, passwordConfirmation: String): User =
        api.signup(name, email, password, passwordConfirmation).user.also { _currentUser.value = it }

    override suspend fun signOut() {
        try {
            api.logout()
        } finally {
            _currentUser.value = null
        }
    }

    override suspend fun refreshProfile(): User = api.profile().also { _currentUser.value = it }
}
