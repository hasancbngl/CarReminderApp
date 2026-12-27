package com.hasancbngl.carreminderapp.core.domain.reminder

import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import com.hasancbngl.carreminderapp.core.domain.tracking.DatedItem
import com.hasancbngl.carreminderapp.core.domain.tracking.KM_PROMPT_DAYS
import com.hasancbngl.carreminderapp.core.domain.tracking.OilChangeItem
import com.hasancbngl.carreminderapp.core.domain.tracking.OilDueReason
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.domain.tracking.trackedItems
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.math.ceil
import kotlin.time.Instant

/**
 * The plan, plus the oil alerts it schedules for the first time with their fire time. Remember
 * them (see [ReminderStateLocalDataSource]) so each alert goes out once per oil change cycle.
 */
data class ReminderPlan(
    val reminders: List<PlannedReminder>,
    val newlySentOilAlerts: Map<String, Instant>,
)

/**
 * Every reminder still to come, nearest first, all at [time] local time:
 * - each item (insurance, kasko, vehicle inspection, MTV, and the oil change due date) 14, 7
 *   and 3 days before its due date. Overdue items get no further reminders.
 * - the oil km alert when the km reaches 90% of the interval: on the day the average km/day
 *   says it will, or at the next notification time once it is reached. It goes out once per
 *   oil change cycle: [sentOilAlerts] maps the cycles already alerted to their fire time; one
 *   still to come is kept at that time, one in the past is not repeated.
 * - one km prompt for all cars, every 14 days after the oldest "last km entry" among them.
 */
fun planReminders(
    cars: List<CarWithKm>,
    time: LocalTime,
    now: Instant,
    timeZone: TimeZone,
    sentOilAlerts: Map<String, Instant>,
): ReminderPlan {
    val today = now.toLocalDateTime(timeZone).date
    val reminders = mutableListOf<PlannedReminder>()
    val newlySent = mutableMapOf<String, Instant>()
    fun at(date: LocalDate): Instant = date.atTime(time).toInstant(timeZone)
    fun nextNotificationTime(): Instant = at(today).takeIf { it > now } ?: at(today.plus(DatePeriod(days = 1)))

    cars.forEach { carWithKm ->
        val car = carWithKm.car
        trackedItems(carWithKm, today).forEach { item ->
            if (item is OilChangeItem) {
                oilAlert(car.id, car.plate, car.lastOilChangeKm, item, today, sentOilAlerts, ::at, ::nextNotificationTime, now)
                    ?.let { (reminder, isNew) ->
                        reminders += reminder
                        if (isNew) newlySent[reminder.key] = reminder.fireAt
                    }
            }
            val due = when (item) {
                is DatedItem -> item.dueDate
                is OilChangeItem -> item.dueDate?.takeIf { item.reason != OilDueReason.KM_LIMIT_REACHED }
            } ?: return@forEach
            REMINDER_DAYS_BEFORE.forEach { days ->
                val fireAt = at(due.minus(DatePeriod(days = days)))
                if (fireAt > now) {
                    reminders += PlannedReminder(
                        key = "due-${car.id}-${item.type.name}-$due-$days",
                        fireAt = fireAt,
                        content = ReminderContent.ItemDue(
                            carId = car.id,
                            plate = car.plate,
                            name = car.name,
                            type = item.type,
                            isJanuaryMtv = item is DatedItem && item.type == TrackedItemType.MTV && item.isJanuaryMtv,
                            dueDate = due,
                            daysBefore = days,
                        ),
                    )
                }
            }
        }
    }
    kmPrompt(cars, today, now, ::at)?.let(reminders::add)
    return ReminderPlan(reminders.sortedBy { it.fireAt }, newlySent)
}

/** Key of the oil alert for one oil change cycle. */
fun oilAlertKey(carId: Long, lastOilChangeKm: Int): String = "oil-$carId-$lastOilChangeKm"

private fun oilAlert(
    carId: Long,
    plate: String,
    lastOilChangeKm: Int,
    oil: OilChangeItem,
    today: LocalDate,
    sent: Map<String, Instant>,
    at: (LocalDate) -> Instant,
    nextNotificationTime: () -> Instant,
    now: Instant,
): Pair<PlannedReminder, Boolean>? {
    val key = oilAlertKey(carId, lastOilChangeKm)
    val thresholdKm = (oil.intervalKm.toLong() * OIL_ALERT_PERCENT + 99) / 100
    val content = ReminderContent.OilKm(carId, plate, oil.kmUsed, oil.intervalKm)
    sent[key]?.let { firesAt ->
        return if (firesAt > now) PlannedReminder(key, firesAt, content) to false else null
    }
    if (oil.kmLeft <= 0) return null
    val kmToThreshold = thresholdKm - oil.kmUsed
    if (kmToThreshold <= 0) {
        return PlannedReminder(key, nextNotificationTime(), content) to true
    }
    val average = oil.averageKmPerDay ?: return null
    val days = ceil(kmToThreshold / average)
    if (days > 36_500) return null
    val date = today.plus(DatePeriod(days = days.toInt()))
    val projected = content.copy(kmUsed = thresholdKm.toInt())
    return PlannedReminder(key, at(date), projected) to false
}

/** The first "every 14 days after the oldest last km entry" moment that is still to come. */
private fun kmPrompt(
    cars: List<CarWithKm>,
    today: LocalDate,
    now: Instant,
    at: (LocalDate) -> Instant,
): PlannedReminder? {
    val oldest = cars.mapNotNull { it.latestKmEntry?.date }.minOrNull() ?: return null
    var periods = maxOf(1, oldest.daysUntil(today) / KM_PROMPT_DAYS)
    while (at(oldest.plus(DatePeriod(days = periods * KM_PROMPT_DAYS))) <= now) periods++
    return PlannedReminder(
        key = "km-prompt",
        fireAt = at(oldest.plus(DatePeriod(days = periods * KM_PROMPT_DAYS))),
        content = ReminderContent.KmPrompt(carId = cars.singleOrNull()?.car?.id),
    )
}
