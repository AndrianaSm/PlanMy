package com.example.planmy.presentation.profile.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.User
import com.example.planmy.presentation.common.composables.InitialsAvatar
import com.example.planmy.presentation.common.composables.PmCard
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyType

@Composable
fun ProfileHeaderCard(user: User?) {
    PmCard(corner = 22.dp) {
        Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            InitialsAvatar(user?.initials ?: user?.name?.take(2)?.uppercase().orEmpty(), 68.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(user?.name.orEmpty(), style = PlanMyType.Section, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(user?.email.orEmpty(), style = PlanMyType.Meta, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Preview
@Composable
private fun ProfileHeaderCardPreview() = PreviewSurface { ProfileHeaderCard(PreviewData.user) }
