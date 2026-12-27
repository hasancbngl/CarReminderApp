package com.hasancbngl.carreminderapp.core.presentation.tracking

import androidx.compose.runtime.Composable
import com.hasancbngl.carreminderapp.core.designsystem.icon.TrackedItemKind
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import com.hasancbngl.carreminderapp.core.domain.tracking.DatedItem
import com.hasancbngl.carreminderapp.core.domain.tracking.ItemStatus
import com.hasancbngl.carreminderapp.core.domain.tracking.OilChangeItem
import com.hasancbngl.carreminderapp.core.domain.tracking.OilDueReason
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItem
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.ago_days
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.ago_today
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.ago_yesterday
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.approx_days
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.approx_months
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.approx_now
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.approx_weeks
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.chip_days
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.chip_days_overdue
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.chip_km_left
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.chip_km_limit_reached
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.chip_today
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.chip_tomorrow
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.item_insurance
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.item_kasko
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.item_mtv
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.item_mtv_january
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.item_mtv_july
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.item_oil_change
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.item_vehicle_inspection
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.oil_km_no_estimate
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.oil_km_since_last_change
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.oil_sub_estimate
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.oil_sub_km_only
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.oil_sub_km_past
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.oil_sub_no_estimate_time_limit
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.oil_sub_time_limit
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.sub_ok
import com.hasancbngl.carreminderapp.core.presentation.generated.resources.sub_was_due
import com.hasancbngl.carreminderapp.core.presentation.util.UiText
import com.hasancbngl.carreminderapp.core.presentation.util.toDayMonthText
import com.hasancbngl.carreminderapp.core.presentation.util.toGroupedText
import com.hasancbngl.carreminderapp.core.presentation.util.toShortDateText
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import com.hasancbngl.carreminderapp.core.designsystem.component.ItemStatus as UiItemStatus

/*
 * How tracked items read on every screen (prototype.js `items`, `oilInfo`, `chipOf`). The texts
 * are built here so the car list and the car detail read the same.
 */

fun ItemStatus.toUiStatus(): UiItemStatus = when (this) {
    ItemStatus.OK -> UiItemStatus.Ok
    ItemStatus.DUE_SOON -> UiItemStatus.DueSoon
    ItemStatus.OVERDUE -> UiItemStatus.Overdue
}

fun TrackedItemType.toKind(): TrackedItemKind = when (this) {
    TrackedItemType.INSURANCE -> TrackedItemKind.Insurance
    TrackedItemType.KASKO -> TrackedItemKind.Kasko
    TrackedItemType.VEHICLE_INSPECTION -> TrackedItemKind.Inspection
    TrackedItemType.OIL_CHANGE -> TrackedItemKind.Oil
    TrackedItemType.MTV -> TrackedItemKind.Mtv
}

fun HistoryType.toKind(): TrackedItemKind = when (this) {
    HistoryType.INSURANCE -> TrackedItemKind.Insurance
    HistoryType.KASKO -> TrackedItemKind.Kasko
    HistoryType.VEHICLE_INSPECTION -> TrackedItemKind.Inspection
    HistoryType.OIL_CHANGE -> TrackedItemKind.Oil
    HistoryType.MTV_JANUARY, HistoryType.MTV_JULY -> TrackedItemKind.Mtv
}

/** "Insurance", "Vehicle inspection", "MTV (January)", … */
@Composable
fun TrackedItem.titleText(): String =
    if (this is DatedItem && type == TrackedItemType.MTV) {
        stringResource(if (isJanuaryMtv) Res.string.item_mtv_january else Res.string.item_mtv_july)
    } else {
        type.titleText()
    }

/** Item name without the MTV half: "MTV". */
@Composable
fun TrackedItemType.titleText(): String = stringResource(
    when (this) {
        TrackedItemType.INSURANCE -> Res.string.item_insurance
        TrackedItemType.KASKO -> Res.string.item_kasko
        TrackedItemType.VEHICLE_INSPECTION -> Res.string.item_vehicle_inspection
        TrackedItemType.OIL_CHANGE -> Res.string.item_oil_change
        TrackedItemType.MTV -> Res.string.item_mtv
    },
)

@Composable
fun HistoryType.titleText(): String = stringResource(
    when (this) {
        HistoryType.INSURANCE -> Res.string.item_insurance
        HistoryType.KASKO -> Res.string.item_kasko
        HistoryType.VEHICLE_INSPECTION -> Res.string.item_vehicle_inspection
        HistoryType.OIL_CHANGE -> Res.string.item_oil_change
        HistoryType.MTV_JANUARY -> Res.string.item_mtv_january
        HistoryType.MTV_JULY -> Res.string.item_mtv_july
    },
)

/** Status chip: "5 days overdue", "Today", "Tomorrow", "86 days", "Km limit reached", "600 km left". */
@Composable
fun TrackedItem.chipText(): String = when {
    this is OilChangeItem && reason == OilDueReason.KM_LIMIT_REACHED ->
        stringResource(Res.string.chip_km_limit_reached)
    this is OilChangeItem && reason == OilDueReason.KM_ONLY ->
        stringResource(Res.string.chip_km_left, kmLeft.toGroupedText())
    else -> daysChipText(daysLeft)
}

@Composable
fun daysChipText(daysLeft: Int): String = when {
    daysLeft < 0 -> pluralStringResource(Res.plurals.chip_days_overdue, -daysLeft, -daysLeft)
    daysLeft == 0 -> stringResource(Res.string.chip_today)
    daysLeft == 1 -> stringResource(Res.string.chip_tomorrow)
    else -> pluralStringResource(Res.plurals.chip_days, daysLeft, daysLeft)
}

/**
 * The line under the item title. Dated items: "Was due 10 Dec 2026" (overdue), "14 Jan 2027"
 * (due soon) or "14 Mar 2027 · 83 days" (OK). Oil follows `oilInfo` in the prototype.
 */
@Composable
fun TrackedItem.subtitleText(today: LocalDate): String = when (this) {
    is DatedItem -> when (status) {
        ItemStatus.OVERDUE -> stringResource(Res.string.sub_was_due, dueDate.toShortDateText())
        ItemStatus.DUE_SOON -> dueDate.toShortDateText()
        ItemStatus.OK -> pluralStringResource(Res.plurals.sub_ok, daysLeft, dueDate.toShortDateText(), daysLeft)
    }
    is OilChangeItem -> oilSubtitle(today)
}

@Composable
private fun OilChangeItem.oilSubtitle(today: LocalDate): String = when (reason) {
    OilDueReason.KM_LIMIT_REACHED ->
        stringResource(Res.string.oil_sub_km_past, (-kmLeft).toGroupedText(), kmDue.toGroupedText())
    OilDueReason.ESTIMATE -> {
        val date = requireNotNull(estimatedDate)
        val dateText = if (date.year == today.year) date.toDayMonthText() else date.toShortDateText()
        stringResource(Res.string.oil_sub_estimate, approxText(daysLeft), dateText)
    }
    OilDueReason.TIME_LIMIT -> {
        val limit = requireNotNull(timeLimitDate).toShortDateText()
        if (estimatedDate == null) {
            stringResource(Res.string.oil_sub_no_estimate_time_limit, kmDue.toGroupedText(), limit)
        } else {
            stringResource(Res.string.oil_sub_time_limit, limit)
        }
    }
    OilDueReason.KM_ONLY -> stringResource(Res.string.oil_sub_km_only, kmDue.toGroupedText())
}

/** "9,400 / 10,000 km since last change", with a hint while there is no estimate. */
@Composable
fun OilChangeItem.kmProgressText(): String = stringResource(
    if (averageKmPerDay != null) Res.string.oil_km_since_last_change else Res.string.oil_km_no_estimate,
    kmUsed.toGroupedText(),
    intervalKm.toGroupedText(),
)

/** Share of the interval used, for the oil progress bar. */
val OilChangeItem.progressFraction: Float
    get() = if (intervalKm <= 0) 1f else kmUsed.toFloat() / intervalKm

/** "now", "~5 days", "~3 weeks", "~4 months". */
@Composable
fun approxText(days: Int): String = when (val unit = approxUnit(days)) {
    ApproxUnit.Now -> stringResource(Res.string.approx_now)
    is ApproxUnit.Days -> pluralStringResource(Res.plurals.approx_days, unit.count, unit.count)
    is ApproxUnit.Weeks -> pluralStringResource(Res.plurals.approx_weeks, unit.count, unit.count)
    is ApproxUnit.Months -> pluralStringResource(Res.plurals.approx_months, unit.count, unit.count)
}

internal sealed interface ApproxUnit {
    data object Now : ApproxUnit
    data class Days(val count: Int) : ApproxUnit
    data class Weeks(val count: Int) : ApproxUnit
    data class Months(val count: Int) : ApproxUnit
}

/** Under 14 days in days, under 60 in weeks, else in months (rounded half up, like `Math.round`). */
internal fun approxUnit(days: Int): ApproxUnit = when {
    days <= 0 -> ApproxUnit.Now
    days < 14 -> ApproxUnit.Days(days)
    days < 60 -> ApproxUnit.Weeks(roundDiv(days, 7))
    else -> ApproxUnit.Months(roundDiv(days, 30))
}

private fun roundDiv(value: Int, by: Int): Int = ((value.toLong() * 2 + by) / (by * 2)).toInt()

/** "today", "yesterday", "20 days ago". */
@Composable
fun LocalDate.agoText(today: LocalDate): String {
    val days = daysUntil(today)
    return when {
        days <= 0 -> stringResource(Res.string.ago_today)
        days == 1 -> stringResource(Res.string.ago_yesterday)
        else -> pluralStringResource(Res.plurals.ago_days, days, days)
    }
}

/** The item title as [UiText], for messages built outside composition. */
fun HistoryType.titleUiText(): UiText = UiText.Resource(
    when (this) {
        HistoryType.INSURANCE -> Res.string.item_insurance
        HistoryType.KASKO -> Res.string.item_kasko
        HistoryType.VEHICLE_INSPECTION -> Res.string.item_vehicle_inspection
        HistoryType.OIL_CHANGE -> Res.string.item_oil_change
        HistoryType.MTV_JANUARY -> Res.string.item_mtv_january
        HistoryType.MTV_JULY -> Res.string.item_mtv_july
    },
)
