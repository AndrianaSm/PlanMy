package com.example.planmy.presentation.common

import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.error_generic

import com.example.planmy.domain.model.ApiException

/** Backend and validation messages are shown as-is; anything else gets a generic message. */
fun Throwable.userMessage(): UiText = when (this) {
    is ApiException, is IllegalArgumentException -> message?.let(UiText::Dynamic)
    else -> null
} ?: UiText.Resource(Res.string.error_generic)
