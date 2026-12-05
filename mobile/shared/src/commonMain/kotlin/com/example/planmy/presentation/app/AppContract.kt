package com.example.planmy.presentation.app

import com.example.planmy.domain.model.User
import com.example.planmy.presentation.common.UiText

data class AppState(
    val isSignedIn: Boolean = false,
    val user: User? = null,
    /** Initial data load after sign-in / app start; drives the splash and the top progress bar. */
    val isRefreshing: Boolean = false,
    /** True for the splash's minimum time on app start, so it doesn't just flash by. */
    val holdSplash: Boolean = false,
) {
    val showSplash: Boolean get() = isSignedIn && ((user == null && isRefreshing) || holdSplash)
}

sealed interface AppEffect {
    data class ShowMessage(val text: UiText) : AppEffect
}
