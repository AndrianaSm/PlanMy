package com.example.planmy.domain.usecase

import com.example.planmy.domain.model.User
import com.example.planmy.domain.repository.AuthRepository
import com.example.planmy.domain.repository.ConversationRepository
import com.example.planmy.domain.repository.MessageRepository
import com.example.planmy.domain.repository.EventRepository
import com.example.planmy.domain.session.PlanningSession
import kotlinx.coroutines.flow.StateFlow

class ObserveSignedInUseCase(private val auth: AuthRepository) {
    operator fun invoke(): StateFlow<Boolean> = auth.isSignedIn
}

class ObserveCurrentUserUseCase(private val auth: AuthRepository) {
    operator fun invoke(): StateFlow<User?> = auth.currentUser
}

class SignInUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): User = auth.signIn(email.trim(), password)
}

class SignUpUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(name: String, email: String, password: String, passwordConfirmation: String): User =
        auth.signUp(name.trim(), email.trim(), password, passwordConfirmation)
}

class RefreshProfileUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(): User = auth.refreshProfile()
}

class SignOutUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke() = auth.signOut()
}

/** Drops everything cached for the previous user, after sign-out or an expired token. */
class ClearUserDataUseCase(
    private val events: EventRepository,
    private val conversations: ConversationRepository,
    private val messages: MessageRepository,
    private val planning: PlanningSession,
) {
    operator fun invoke() {
        events.clear()
        conversations.clear()
        messages.clear()
        planning.select(null)
    }
}
