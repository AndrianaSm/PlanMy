package com.example.planmy.presentation.plan.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.planmy.presentation.common.composables.BrandSymbol
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.plan_hero_body
import planmy.shared.generated.resources.plan_hero_title

/** Home hero: navy card with the puzzle symbol on a cream tile (the artwork's own background). */
@Composable
fun PlanHero() {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(PlanMyColors.Navy).padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(Res.string.plan_hero_title), style = PlanMyType.Section.copy(color = PlanMyColors.Paper))
            Text(
                stringResource(Res.string.plan_hero_body),
                style = PlanMyType.Meta.copy(color = PlanMyColors.SoftLavender, fontSize = 12.sp, lineHeight = 17.sp),
            )
        }
        Box(Modifier.clip(RoundedCornerShape(16.dp)).background(PlanMyColors.Cream).padding(horizontal = 8.dp, vertical = 10.dp)) {
            BrandSymbol(96.dp)
        }
    }
}

@Preview
@Composable
private fun PlanHeroPreview() = PreviewSurface { PlanHero() }
