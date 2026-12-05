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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.planmy.domain.model.ChatMessage
import com.example.planmy.presentation.common.display
import com.example.planmy.presentation.common.dividerLabel
import com.example.planmy.presentation.common.parseTimestamp
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.messages_none

/** The chat: provider messages on the left, the user's on the right, with a divider when the day changes. */
@Composable
fun MessageThread(messages: List<ChatMessage>, providerName: String) {
    if (messages.isEmpty()) {
        Text(
            stringResource(Res.string.messages_none, providerName),
            style = PlanMyType.Meta,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        var lastDay: LocalDate? = null
        messages.forEach { message ->
            val sentAt = parseTimestamp(message.sentAt)
            if (sentAt != null && sentAt.date != lastDay) {
                lastDay = sentAt.date
                Text(sentAt.date.dividerLabel(), style = PlanMyType.Caption, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            MessageBubble(message, sentAt?.time?.display())
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage, time: String?) {
    val mine = message.fromUser
    val shape = if (mine) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 5.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 5.dp)
    }
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = if (mine) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.widthIn(max = 286.dp).clip(shape).background(if (mine) PlanMyColors.Navy else PlanMyColors.Paper).padding(15.dp)) {
            Text(
                message.text,
                style = PlanMyType.Body.copy(fontSize = 13.sp, lineHeight = 1.55.em, color = if (mine) PlanMyColors.Paper else PlanMyColors.Charcoal),
            )
        }
        time?.let { Text(it, style = PlanMyType.Caption.copy(fontSize = 9.sp)) }
    }
}

@Preview
@Composable
private fun MessageThreadPreview() = PreviewSurface {
    MessageThread(PreviewData.messages, "Sage & Salt")
    MessageThread(emptyList(), "Sage & Salt")
}
