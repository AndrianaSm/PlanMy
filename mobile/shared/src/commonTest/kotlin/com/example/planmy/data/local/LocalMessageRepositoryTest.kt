package com.example.planmy.data.local

import com.example.planmy.domain.model.Conversation
import com.example.planmy.domain.usecase.SendMessageUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocalMessageRepositoryTest {
    private val conversation = Conversation(5, 3, "Birthday", 1, "The Garden Loft", null, "Your evening is confirmed", "2026-11-22T10:24:00Z")

    @Test
    fun chatStartsFromTheLastMessageFromTheBackend() = runTest {
        val messages = LocalMessageRepository().messages(conversation).first()
        assertEquals(listOf("Your evening is confirmed"), messages.map { it.text })
        assertTrue(!messages.single().fromUser)
    }

    @Test
    fun sentMessageIsFollowedByAnAutomaticReply() = runTest {
        val repository = LocalMessageRepository(now = { "2026-12-01T12:00:00Z" })
        SendMessageUseCase(repository)(conversation, "  Can we visit next week?  ")
        val messages = repository.messages(conversation).first()
        assertEquals(3, messages.size)
        assertEquals("Can we visit next week?", messages[1].text)
        assertTrue(messages[1].fromUser)
        assertTrue(!messages[2].fromUser)
    }

    @Test
    fun blankMessagesAreIgnoredAndClearRemovesSentOnes() = runTest {
        val repository = LocalMessageRepository()
        SendMessageUseCase(repository)(conversation, "   ")
        assertEquals(1, repository.messages(conversation).first().size)
        SendMessageUseCase(repository)(conversation, "Hello")
        repository.clear()
        assertEquals(1, repository.messages(conversation).first().size)
    }
}
