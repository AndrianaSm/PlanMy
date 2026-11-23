package com.example.planmy.presentation.common

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/** Text a ViewModel hands to the UI: a string resource, or text that already came from the backend. */
sealed interface UiText {
    data class Dynamic(val value: String) : UiText
    class Resource(val resource: StringResource, vararg val args: Any) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Resource -> stringResource(resource, *args)
}

suspend fun UiText.resolve(): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Resource -> getString(resource, *args)
}
