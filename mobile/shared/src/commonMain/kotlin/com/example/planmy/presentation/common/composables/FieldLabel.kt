package com.example.planmy.presentation.common.composables

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.plan_field_location

@Composable
fun FieldLabel(text: String) = Text(text, style = PlanMyType.Label)

@Preview
@Composable
private fun FieldLabelPreview() = PreviewSurface { FieldLabel(stringResource(Res.string.plan_field_location)) }
