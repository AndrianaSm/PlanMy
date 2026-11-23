package com.example.planmy.presentation.messages.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.planmy.domain.model.Conversation
import com.example.planmy.presentation.common.display
import com.example.planmy.presentation.common.dividerLabel
import com.example.planmy.presentation.common.parseTimestamp
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.messages_none

/** The conversation's latest message — the only one GET /conversations returns. */
@Composable
fun LastMessage(conversation: Conversation) {
    val text = conversation.lastMessage
    if (text == null) {
        Text(
            stringResource(Res.string.messages_none, conversation.providerName),
            style = PlanMyType.Meta,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        return
    }
    val sentAt = parseTimestamp(conversation.lastMessageAt)
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        sentAt?.let { Text(it.date.dividerLabel(), style = PlanMyType.Caption, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                Modifier.widthIn(max = 286.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 5.dp))
                    .background(PlanMyColors.Paper).padding(15.dp),
            ) { Text(text, style = PlanMyType.Body.copy(fontSize = 13.sp, lineHeight = 1.55.em)) }
            sentAt?.let { Text(it.time.display(), style = PlanMyType.Caption.copy(fontSize = 9.sp)) }
        }
    }
}

@Preview
@Composable
private fun LastMessagePreview() = PreviewSurface {
    LastMessage(PreviewData.conversation)
    LastMessage(PreviewData.conversation.copy(lastMessage = null))
}
