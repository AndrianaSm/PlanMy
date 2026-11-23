package com.example.planmy.domain.repository

import com.example.planmy.domain.model.User
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    /** True while an access token is stored; flips to false on sign-out or when the backend rejects the token. */
    val isSignedIn: StateFlow<Boolean>
    val currentUser: StateFlow<User?>

    suspend fun signIn(email: String, password: String): User
    suspend fun signUp(name: String, email: String, password: String, passwordConfirmation: String): User
    suspend fun signOut()
    suspend fun refreshProfile(): User
}
