package com.hasancbngl.carreminderapp.core.domain.tracking

import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/** Days left at or below which an item is [ItemStatus.DUE_SOON]. */
const val DUE_SOON_DAYS = 14

/** Shown the same way on every screen. Declared from most to least urgent. */
enum class ItemStatus {
    OVERDUE,
    DUE_SOON,
    OK,
}

/** OK with more than 14 days left, due soon with 14 or fewer, overdue once the date has passed. */
fun statusForDaysLeft(daysLeft: Int): ItemStatus = when {
    daysLeft < 0 -> ItemStatus.OVERDUE
    daysLeft <= DUE_SOON_DAYS -> ItemStatus.DUE_SOON
    else -> ItemStatus.OK
}

enum class TrackedItemType {
    INSURANCE,
    KASKO,
    VEHICLE_INSPECTION,
    OIL_CHANGE,
    MTV,
}

/** One tracked item of a car with its status for a given day. */
sealed interface TrackedItem {
    val type: TrackedItemType
    val status: ItemStatus

    /** Days until the due date; negative when overdue. Used to sort items of the same status. */
    val daysLeft: Int
}

/**
 * Insurance, kasko, vehicle inspection or MTV: due on a fixed date.
 *
 * @property isJanuaryMtv for [TrackedItemType.MTV] only: `true` for the 31 January half.
 */
data class DatedItem(
    override val type: TrackedItemType,
    val dueDate: LocalDate,
    override val daysLeft: Int,
    override val status: ItemStatus,
    val isJanuaryMtv: Boolean = false,
) : TrackedItem

/**
 * Every item of [car] for [today], most urgent first (overdue, then due soon, then OK; within a
 * status the fewest days left first; ties keep the order insurance, kasko, vehicle inspection,
 * MTV, oil change). Kasko only appears when an end date is set, MTV only when it is on.
 */
fun trackedItems(car: CarWithKm, today: LocalDate): List<TrackedItem> {
    val c = car.car
    val items = buildList {
        add(dated(TrackedItemType.INSURANCE, c.insuranceEndDate, today))
        c.kaskoEndDate?.let { add(dated(TrackedItemType.KASKO, it, today)) }
        add(dated(TrackedItemType.VEHICLE_INSPECTION, c.nextInspectionDate, today))
        mtvDueDate(c)?.let { add(dated(TrackedItemType.MTV, it, today, isJanuaryMtv = isJanuaryMtv(it))) }
        add(oilChange(c, car.kmEntries, today))
    }
    return items.sortedWith(URGENCY)
}

/** The item a car is shown with on the car list. */
fun mostUrgentItem(car: CarWithKm, today: LocalDate): TrackedItem = trackedItems(car, today).first()

/** Orders by status rank, then by days left. Stable, so equal items keep their input order. */
val URGENCY: Comparator<TrackedItem> = compareBy<TrackedItem>({ it.status.ordinal }, { it.daysLeft })

/** The MTV due date, or `null` when MTV is off. */
fun mtvDueDate(car: Car): LocalDate? = car.mtvNextDueDate?.takeIf { car.isMtvEnabled }

private fun dated(
    type: TrackedItemType,
    due: LocalDate,
    today: LocalDate,
    isJanuaryMtv: Boolean = false,
): DatedItem {
    val days = today.daysUntil(due)
    return DatedItem(type, due, days, statusForDaysLeft(days), isJanuaryMtv)
}
