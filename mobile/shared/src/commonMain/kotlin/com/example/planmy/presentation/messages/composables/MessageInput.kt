package com.example.planmy.presentation.messages.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.composables.PmIcon
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.ic_arrow_up
import planmy.shared.generated.resources.messages_input_hint
import planmy.shared.generated.resources.messages_send

/** Text box pinned under the chat, with a round send button. */
@Composable
fun MessageInput(value: String, canSend: Boolean, onValueChange: (String) -> Unit, onSend: () -> Unit) {
    val sendLabel = stringResource(Res.string.messages_send)
    Row(
        Modifier.fillMaxWidth().background(PlanMyColors.Cream).padding(horizontal = 24.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val shape = RoundedCornerShape(22.dp)
        Box(
            Modifier.weight(1f).heightIn(min = 44.dp).clip(shape).background(PlanMyColors.Paper)
                .border(1.dp, PlanMyColors.Line, shape).padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) Text(stringResource(Res.string.messages_input_hint), style = PlanMyType.Meta.copy(color = PlanMyColors.Muted))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = PlanMyType.Body,
                maxLines = 4,
                cursorBrush = SolidColor(PlanMyColors.Lavender),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Box(
            Modifier.size(44.dp).clip(CircleShape)
                .background(if (canSend) PlanMyColors.Navy else PlanMyColors.SoftLavender)
                .clickable(enabled = canSend, onClick = onSend)
                .semantics { contentDescription = sendLabel },
            contentAlignment = Alignment.Center,
        ) { PmIcon(Res.drawable.ic_arrow_up, 18.dp, if (canSend) PlanMyColors.Paper else PlanMyColors.LavenderIcon) }
    }
}

@Preview
@Composable
private fun MessageInputPreview() = PreviewSurface {
    MessageInput("", canSend = false, onValueChange = {}, onSend = {})
    MessageInput("Can we add a vegetarian menu?", canSend = true, onValueChange = {}, onSend = {})
}
