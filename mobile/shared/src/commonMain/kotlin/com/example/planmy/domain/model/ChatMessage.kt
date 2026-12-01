package com.example.planmy.domain.model

/** One message in a conversation; [sentAt] is an ISO-8601 instant. */
data class ChatMessage(
    val id: String,
    val conversationId: Long,
    val text: String,
    val fromUser: Boolean,
    val sentAt: String?,
)
