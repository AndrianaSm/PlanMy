package com.example.planmy

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController

/**
 * The app makes room for the keyboard itself (imePadding), like on Android. Compose's default on
 * iOS also pans the whole screen up when a focused field would be covered, which doubled the
 * offset and left an empty gap above the keyboard whenever the field was low on the screen.
 */
fun MainViewController() = ComposeUIViewController(configure = { onFocusBehavior = OnFocusBehavior.DoNothing }) { App() }
