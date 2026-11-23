package com.example.planmy.presentation.explore.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.ServiceCategory
import com.example.planmy.presentation.common.composables.Tag
import com.example.planmy.presentation.common.composables.TagTone
import com.example.planmy.presentation.common.label
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.explore_category_all

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryFilters(categories: List<ServiceCategory>, selected: ServiceCategory?, onSelect: (ServiceCategory) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        categories.forEach { category ->
            Tag(
                if (category.value == null) stringResource(Res.string.explore_category_all) else category.label,
                if (category == selected) TagTone.Lavender else TagTone.Sand,
            ) { onSelect(category) }
        }
    }
}

@Preview
@Composable
private fun CategoryFiltersPreview() = PreviewSurface { CategoryFilters(PreviewData.categories, PreviewData.categories.first()) {} }
