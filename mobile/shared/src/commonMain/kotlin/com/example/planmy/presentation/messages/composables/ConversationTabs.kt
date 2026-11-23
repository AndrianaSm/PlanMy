package com.example.planmy.presentation.messages.composables

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Conversation
import com.example.planmy.presentation.common.composables.Tag
import com.example.planmy.presentation.common.composables.TagTone
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface

@Composable
fun ConversationTabs(conversations: List<Conversation>, selected: Conversation, onSelect: (Long) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        conversations.forEach { conversation ->
            Tag(conversation.providerName, if (conversation.id == selected.id) TagTone.Lavender else TagTone.Sand) { onSelect(conversation.id) }
        }
    }
}

@Preview
@Composable
private fun ConversationTabsPreview() = PreviewSurface {
    val other = PreviewData.conversation.copy(id = 6, providerName = PreviewData.providers.last().name)
    ConversationTabs(listOf(PreviewData.conversation, other), PreviewData.conversation) {}
}
