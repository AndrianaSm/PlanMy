package com.example.planmy.presentation.common

import androidx.compose.runtime.Composable
import com.example.planmy.domain.model.EventStatus
import com.example.planmy.domain.model.Provider
import com.example.planmy.domain.model.today
import kotlin.math.abs
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import planmy.shared.generated.resources.Res
import planmy.shared.generated.resources.date_divider
import planmy.shared.generated.resources.date_medium
import planmy.shared.generated.resources.date_short
import planmy.shared.generated.resources.date_today
import planmy.shared.generated.resources.date_with_weekday
import planmy.shared.generated.resources.months_long
import planmy.shared.generated.resources.months_short
import planmy.shared.generated.resources.price_on_request
import planmy.shared.generated.resources.price_per_unit
import planmy.shared.generated.resources.status_cancelled
import planmy.shared.generated.resources.status_confirmed
import planmy.shared.generated.resources.status_planning
import planmy.shared.generated.resources.time_am
import planmy.shared.generated.resources.time_pm
import planmy.shared.generated.resources.weekdays_long
import planmy.shared.generated.resources.weekdays_short

import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** Prices are in Swiss francs. */
const val CURRENCY = "CHF"

/** "CHF 1'800" — whole francs with the Swiss thousands separator. */
fun money(amount: Double): String {
    val rounded = amount.roundToLong()
    val digits = abs(rounded).toString().reversed().chunked(3).joinToString("'").reversed()
    return "$CURRENCY " + (if (rounded < 0) "-" else "") + digits
}

@Composable
fun moneyOrRequest(amount: Double?): String = amount?.let(::money) ?: stringResource(Res.string.price_on_request)

fun parseDate(value: String?): LocalDate? = value?.take(10)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

fun parseTime(value: String?): LocalTime? = value?.let {
    val parts = it.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: return null
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
    runCatching { LocalTime(hour, minute) }.getOrNull()
}

/** ISO timestamp from the API (UTC) → local date-time on this device. */
@OptIn(ExperimentalTime::class)
fun parseTimestamp(value: String?): LocalDateTime? =
    value?.let { runCatching { Instant.parse(it).toLocalDateTime(TimeZone.currentSystemDefault()) }.getOrNull() }

/** "Oct 24" */
@Composable
fun LocalDate.short(): String = stringResource(Res.string.date_short, stringArrayResource(Res.array.months_short)[month.ordinal], day)

/** "Oct 24, 2026" */
@Composable
fun LocalDate.medium(): String = stringResource(Res.string.date_medium, short(), year)

/** "Sat, Oct 24" */
@Composable
fun LocalDate.withWeekday(): String =
    stringResource(Res.string.date_with_weekday, stringArrayResource(Res.array.weekdays_short)[dayOfWeek.ordinal], short())

/** "TODAY, OCTOBER 6" divider above a message. */
@Composable
fun LocalDate.dividerLabel(): String {
    val day = if (this == today()) stringResource(Res.string.date_today) else stringArrayResource(Res.array.weekdays_long)[dayOfWeek.ordinal]
    return stringResource(Res.string.date_divider, day, stringArrayResource(Res.array.months_long)[month.ordinal], this.day).uppercase()
}

/** "6:00 PM" */
@Composable
fun LocalTime.display(): String = "${hour12()}:${minute.toString().padStart(2, '0')} ${meridiem()}"

/** "6 PM", or "6:30 PM" when minutes matter. */
@Composable
fun LocalTime.compact(): String = if (minute == 0) "${hour12()} ${meridiem()}" else display()

private fun LocalTime.hour12() = if (hour % 12 == 0) 12 else hour % 12

@Composable
private fun LocalTime.meridiem() = stringResource(if (hour < 12) Res.string.time_am else Res.string.time_pm)

@Composable
fun EventStatus.label(): String = stringResource(
    when (this) {
        EventStatus.PLANNING -> Res.string.status_planning
        EventStatus.CONFIRMED -> Res.string.status_confirmed
        EventStatus.CANCELLED -> Res.string.status_cancelled
    },
)

/** Backend values such as "VENUE" or "CONFIRMED" shown as "Venue", "Confirmed". */
fun String.titleCase(): String = lowercase().split(" ").joinToString(" ") { it.replaceFirstChar(Char::uppercase) }

/** "CHF 1'800 / event", "CHF 30 / guest" — the API sends units as PER_EVENT, PER_GUEST, PER_HOUR… */
@Composable
fun Provider.priceLabel(): String {
    val amount = price ?: return stringResource(Res.string.price_on_request)
    val unit = priceUnit?.takeIf { it.isNotBlank() }?.removePrefix("PER_")?.replace('_', ' ')?.lowercase()
    return if (unit == null) money(amount) else stringResource(Res.string.price_per_unit, money(amount), unit)
}

/** "VENUE  ·  BROOKLYN" — backend values only. */
fun Provider.metaLine(): String = listOfNotNull(category, location?.substringBefore(",")?.trim()).joinToString("  ·  ").uppercase()
