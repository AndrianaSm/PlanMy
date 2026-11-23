package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyType
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.profile_all_events
import planmy.shared.generated.resources.profile_next_event

@Composable
fun SectionHeading(title: String, link: String? = null, onLink: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = PlanMyType.Section, modifier = Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (link != null) {
            Text(
                link,
                style = PlanMyType.Link,
                modifier = Modifier.padding(start = 12.dp).then(if (onLink != null) Modifier.clickable(onClick = onLink) else Modifier),
            )
        }
    }
}

@Preview
@Composable
private fun SectionHeadingPreview() = PreviewSurface {
    SectionHeading(stringResource(Res.string.profile_next_event), stringResource(Res.string.profile_all_events)) {}
}
