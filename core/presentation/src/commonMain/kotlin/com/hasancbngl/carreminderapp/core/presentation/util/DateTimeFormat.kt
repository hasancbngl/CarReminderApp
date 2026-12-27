package com.hasancbngl.carreminderapp.core.presentation.util

import androidx.compose.runtime.Composable
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.months_long
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.months_short
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringArrayResource

/*
 * Dates and times as the design system shows them (Foundations · Dates & numbers). The language
 * follows the app language: month names come from `values` / `values-tr`, so the device language
 * picks them, with English as the fallback.
 *
 *   short  14 Mar 2027   ·  14 Mar 2027
 *   long   14 March 2027 ·  14 Mart 2027
 *   time   10:00         ·  10:00
 */

/** "14 Mar 2027": what date fields, item rows and history entries show. */
@Composable
fun LocalDate.toShortDateText(): String = formatDate(this, stringArrayResource(Res.array.months_short))

/** "14 March 2027" / "14 Mart 2027". */
@Composable
fun LocalDate.toLongDateText(): String = formatDate(this, stringArrayResource(Res.array.months_long))

/** "December 2026" / "Aralık 2026": the month headers in History. */
@Composable
fun LocalDate.toMonthYearText(): String = formatMonthYear(this, stringArrayResource(Res.array.months_long))

/** "9 Jan": day and short month, for dates in the current context year. */
@Composable
fun LocalDate.toDayMonthText(): String = formatDayMonth(this, stringArrayResource(Res.array.months_short))

/** "10:00": 24-hour, the same in English and Turkish. */
@Composable
fun LocalTime.toTimeText(): String = formatTime(this)

/** `<day> <month name> <year>`, day without a leading zero ("2 May 2027"). */
internal fun formatDate(date: LocalDate, monthNames: List<String>): String {
    require(monthNames.size == 12) { "Expected 12 month names, got ${monthNames.size}" }
    return "${date.day} ${monthNames[date.month.ordinal]} ${date.year}"
}

internal fun formatMonthYear(date: LocalDate, monthNames: List<String>): String {
    require(monthNames.size == 12) { "Expected 12 month names, got ${monthNames.size}" }
    return "${monthNames[date.month.ordinal]} ${date.year}"
}

internal fun formatDayMonth(date: LocalDate, monthNames: List<String>): String {
    require(monthNames.size == 12) { "Expected 12 month names, got ${monthNames.size}" }
    return "${date.day} ${monthNames[date.month.ordinal]}"
}

/** Zero-padded 24-hour `HH:mm`; seconds are not shown. */
internal fun formatTime(time: LocalTime): String =
    "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"
