package com.example.planmy.presentation.events.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.composables.ProgressBar
import com.example.planmy.presentation.common.composables.SectionHeading
import com.example.planmy.presentation.common.money
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import kotlin.math.abs
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.event_booked_of
import planmy.shared.generated.resources.event_budget
import planmy.shared.generated.resources.event_budget_left
import planmy.shared.generated.resources.event_over_budget

@Composable
fun BudgetCard(booked: Double, budget: Double, left: Double) {
    PmCard(color = PlanMyColors.SoftLavender, padding = 18.dp, spacing = 14.dp) {
        SectionHeading(stringResource(Res.string.event_budget))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(money(booked), style = PlanMyType.Section)
                Text(stringResource(Res.string.event_booked_of, money(budget)), style = PlanMyType.Meta)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(money(abs(left)), style = PlanMyType.Section.copy(color = if (left >= 0) PlanMyColors.Lavender else PlanMyColors.Error))
                Text(stringResource(if (left >= 0) Res.string.event_budget_left else Res.string.event_over_budget), style = PlanMyType.Meta)
            }
        }
        ProgressBar(if (budget > 0) (booked / budget).toFloat() else 0f)
    }
}

@Preview
@Composable
private fun BudgetCardPreview() = PreviewSurface {
    BudgetCard(booked = 3650.0, budget = 6000.0, left = 2350.0)
    BudgetCard(booked = 1800.0, budget = 100.0, left = -1700.0)
}
