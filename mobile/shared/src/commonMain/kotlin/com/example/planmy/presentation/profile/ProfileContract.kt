package com.example.planmy.presentation.profile

import com.example.planmy.domain.model.ProfileSummary
import com.example.planmy.domain.model.User

data class ProfileState(
    val user: User? = null,
    val summary: ProfileSummary = ProfileSummary(0, 0, 0, null),
    val isSigningOut: Boolean = false,
    /** The events behind the summary are still loading. */
    val isLoading: Boolean = false,
)

sealed interface ProfileEvent {
    data object SignOut : ProfileEvent
}
