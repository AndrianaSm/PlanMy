package com.example.planmy.presentation.common.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Brand palette from the PlanMy Puzzle Celebration logo (navy #172B4D, lavender #9680B4,
 * cream #FFF8F2, orange #FFA333), mapped to roles that keep WCAG AA text contrast:
 * brand lavender and orange are used for fills/icons, darker derived tones for text.
 */
object PlanMyColors {
    /** Warm cream — app background; matches the logo artwork's background. */
    val Cream = Color(0xFFFFF8F2)
    val Paper = Color(0xFFFFFFFF)
    /** Deep navy — primary text and primary actions (14:1 with white). */
    val Navy = Color(0xFF172B4D)
    val Charcoal = Navy
    /** Brand lavender — icons, illustrations, decorative fills. */
    val BrandLavender = Color(0xFF9680B4)
    val LavenderIcon = BrandLavender
    /** Deeper lavender for text and links on light surfaces (5.9:1 on cream). */
    val Lavender = Color(0xFF6B5793)
    val SoftLavender = Color(0xFFEFE9F6)
    val PaleLavender = Color(0xFFF6F2FA)
    /** Celebration orange — stars, progress, highlights. */
    val Orange = Color(0xFFFFA333)
    val SoftOrange = Color(0xFFFFF0DE)
    /** Orange-brown for text on [SoftOrange] (4.7:1). */
    val OrangeText = Color(0xFFA35A00)
    val Sage = Color(0xFF4F7A65)
    val SoftSage = Color(0xFFE8F2EC)
    val Sand = Color(0xFFF4ECE2)
    val Line = Color(0xFFEBE2D8)
    /** Navy-grey secondary text (5.2:1 on cream). */
    val Muted = Color(0xFF5E6A80)
    val Error = Color(0xFFB3261E)
}

object PlanMySpacing {
    val ScreenMargin = 24.dp
    val SectionGap = 20.dp
}

object PlanMyType {
    val Title = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.SemiBold, lineHeight = 1.25.em, letterSpacing = (-0.56).sp, color = PlanMyColors.Charcoal)
    val BigNumber = Title
    val Section = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, lineHeight = 1.25.em, letterSpacing = (-0.36).sp, color = PlanMyColors.Charcoal)
    val CardTitle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = PlanMyColors.Charcoal)
    val Body = TextStyle(fontSize = 14.sp, color = PlanMyColors.Charcoal)
    val BodyMuted = TextStyle(fontSize = 14.sp, lineHeight = 1.4.em, color = PlanMyColors.Muted)
    val Button = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    val ItemTitle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PlanMyColors.Charcoal)
    val Label = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PlanMyColors.Charcoal)
    val Link = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = PlanMyColors.Lavender)
    val Meta = TextStyle(fontSize = 11.sp, color = PlanMyColors.Muted)
    val Tag = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)
    val Caption = TextStyle(fontSize = 10.sp, color = PlanMyColors.Muted)
    val Status = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Medium, color = PlanMyColors.Sage)
}

@Composable
fun PlanMyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PlanMyColors.Navy,
            onPrimary = PlanMyColors.Paper,
            primaryContainer = PlanMyColors.SoftLavender,
            onPrimaryContainer = PlanMyColors.Lavender,
            secondary = PlanMyColors.Lavender,
            tertiary = PlanMyColors.Orange,
            background = PlanMyColors.Cream,
            onBackground = PlanMyColors.Charcoal,
            surface = PlanMyColors.Paper,
            onSurface = PlanMyColors.Charcoal,
            surfaceContainerHigh = PlanMyColors.Paper,
            surfaceContainerHighest = PlanMyColors.Paper,
            onSurfaceVariant = PlanMyColors.Muted,
            outline = PlanMyColors.Line,
            outlineVariant = PlanMyColors.Line,
            error = PlanMyColors.Error,
        ),
        content = content,
    )
}
