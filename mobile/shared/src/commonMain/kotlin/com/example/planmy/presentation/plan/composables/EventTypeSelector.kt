package com.example.planmy.presentation.plan.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.composables.CompactButton
import com.example.planmy.presentation.common.composables.FieldLabel
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.plan.EventTypeOptions
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.plan_field_event_type

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventTypeSelector(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FieldLabel(stringResource(Res.string.plan_field_event_type))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option -> CompactButton(option, selected = selected.equals(option, ignoreCase = true)) { onSelect(option) } }
        }
    }
}

@Preview
@Composable
private fun EventTypeSelectorPreview() = PreviewSurface { EventTypeSelector(EventTypeOptions, EventTypeOptions.first()) {} }
