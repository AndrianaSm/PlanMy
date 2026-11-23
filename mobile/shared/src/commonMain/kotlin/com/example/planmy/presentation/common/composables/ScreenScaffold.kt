package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyTheme
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.events_empty_body
import planmy.shared.generated.resources.events_empty_title
import planmy.shared.generated.resources.profile_title

/** Scrollable page: optional top bar, the 28sp header, then 24dp-margin content with 20dp gaps. */
@Composable
fun ScreenScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    headerAction: (@Composable () -> Unit)? = null,
    topBar: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        topBar?.invoke()
        ScreenHeader(title, onBack, subtitle, headerAction)
        Column(
            Modifier.padding(start = 24.dp, end = 24.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            content = content,
        )
    }
}

@Preview
@Composable
private fun ScreenScaffoldPreview() = PlanMyTheme {
    Box(Modifier.background(PlanMyColors.Cream)) {
        ScreenScaffold(stringResource(Res.string.profile_title), topBar = { BrandTopBar(PreviewData.user.initials) {} }) {
            EmptyState(stringResource(Res.string.events_empty_title), stringResource(Res.string.events_empty_body))
        }
    }
}
