package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager

/**
 * Closes the keyboard when the user taps outside a text field. The iOS number pad has no
 * Done/Return key, so this is the way to dismiss it there. Taps on buttons and fields are
 * consumed by them first, so they still work as usual.
 */
fun Modifier.dismissKeyboardOnTap(): Modifier = composed {
    val focusManager = LocalFocusManager.current
    pointerInput(focusManager) { detectTapGestures(onTap = { focusManager.clearFocus() }) }
}
