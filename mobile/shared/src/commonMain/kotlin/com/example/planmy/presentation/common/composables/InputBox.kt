package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.ic_calendar_days
import planmy.shared.generated.resources.ic_chevron_down
import planmy.shared.generated.resources.plan_hint_date
import planmy.shared.generated.resources.plan_hint_location

/** 54dp bordered field, used both for pickers ([onClick]) and free text ([onValueChange]). */
@Composable
fun InputBox(
    value: String,
    onValueChange: ((String) -> Unit)? = null,
    placeholder: String = "",
    leadingIcon: DrawableResource? = null,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    textStyle: TextStyle = PlanMyType.Body,
    corner: Dp = 12.dp,
    height: Dp = 54.dp,
    trailing: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(corner)
    val focusManager = LocalFocusManager.current
    Row(
        Modifier.fillMaxWidth().height(height).clip(shape).background(PlanMyColors.Paper)
            .border(1.dp, PlanMyColors.Line, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) PmIcon(leadingIcon, 18.dp, if (onClick != null || onValueChange != null) PlanMyColors.LavenderIcon else PlanMyColors.Muted)
        Box(Modifier.weight(1f)) {
            if (onValueChange != null) {
                if (value.isEmpty()) Text(placeholder, style = PlanMyType.Meta.copy(fontSize = 12.sp))
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = textStyle,
                    cursorBrush = SolidColor(PlanMyColors.Lavender),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(value.ifEmpty { placeholder }, style = if (value.isEmpty()) PlanMyType.Meta.copy(fontSize = 12.sp) else textStyle, maxLines = 1)
            }
        }
        if (showChevron) PmIcon(Res.drawable.ic_chevron_down, 14.dp, PlanMyColors.Muted)
        trailing?.invoke()
    }
}

@Preview
@Composable
private fun InputBoxPreview() = PreviewSurface {
    InputBox("", {}, placeholder = stringResource(Res.string.plan_hint_location))
    InputBox(PreviewData.event.location, {})
    InputBox("", placeholder = stringResource(Res.string.plan_hint_date), leadingIcon = Res.drawable.ic_calendar_days, showChevron = true, onClick = {})
}
