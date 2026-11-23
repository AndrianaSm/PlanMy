package com.example.planmy.presentation.messages.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Conversation
import com.example.planmy.presentation.common.composables.Photo
import com.example.planmy.presentation.common.composables.PhotoKind
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.messages_for_event

@Composable
fun ConversationHeader(conversation: Conversation) {
    PmCard(corner = 22.dp) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Photo(conversation.providerImageUrl, Modifier.size(44.dp), 12.dp, PhotoKind.Provider)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(conversation.providerName, style = PlanMyType.Body.copy(fontWeight = PlanMyType.Label.fontWeight))
                Text(stringResource(Res.string.messages_for_event, conversation.eventName), style = PlanMyType.Caption.copy(color = PlanMyColors.Sage))
            }
        }
    }
}

@Preview
@Composable
private fun ConversationHeaderPreview() = PreviewSurface { ConversationHeader(PreviewData.conversation) }
