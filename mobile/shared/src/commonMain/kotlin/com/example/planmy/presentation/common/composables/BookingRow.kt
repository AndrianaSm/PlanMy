package com.example.planmy.presentation.common.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.planmy.domain.model.Booking
import com.example.planmy.presentation.common.money
import com.example.planmy.presentation.common.preview.PreviewData
import com.example.planmy.presentation.common.preview.PreviewSurface
import com.example.planmy.presentation.common.theme.PlanMyColors
import com.example.planmy.presentation.common.theme.PlanMyType
import com.example.planmy.presentation.common.titleCase

/** Thumbnail, three lines and a trailing price — the design's "Booking card". */
@Composable
fun BookingRow(
    imageUrl: String?,
    title: String,
    meta: String,
    status: String?,
    price: String?,
    statusColor: Color = PlanMyColors.Sage,
    imageWidth: Dp = 60.dp,
    imageHeight: Dp = 68.dp,
    photoKind: PhotoKind = PhotoKind.Provider,
) {
    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Photo(imageUrl, Modifier.width(imageWidth).height(imageHeight), 12.dp, photoKind)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = PlanMyType.ItemTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(meta, style = PlanMyType.Meta, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (status != null) Text(status, style = PlanMyType.Status.copy(color = statusColor))
        }
        if (price != null) Text(price, style = PlanMyType.ItemTitle)
    }
}

@Preview
@Composable
private fun BookingRowPreview() = PreviewSurface {
    val booking = PreviewData.booking
    PmCard {
        BookingRow(booking.imageUrl, booking.providerName, booking.category.orEmpty().titleCase(), booking.status.titleCase(), money(booking.price))
    }
}
