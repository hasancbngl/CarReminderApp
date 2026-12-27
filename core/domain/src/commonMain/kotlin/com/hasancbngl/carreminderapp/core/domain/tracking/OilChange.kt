package com.hasancbngl.carreminderapp.core.domain.tracking

import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Km entries older than this many days before the newest entry are left out of the average. */
const val KM_AVERAGE_WINDOW_DAYS = 60

/** An estimate further away than this is treated as "no estimate". */
const val MAX_ESTIMATE_DAYS = 36_500

/** What decides the oil change due date. */
enum class OilDueReason {
    /** The km limit is reached or passed: overdue regardless of dates. */
    KM_LIMIT_REACHED,

    /** The estimated date (from the average km/day) comes first. */
    ESTIMATE,

    /** The time limit comes first. */
    TIME_LIMIT,

    /** No estimate and no time limit: only the km limit applies. */
    KM_ONLY,
}

/**
 * The oil change item.
 *
 * @property kmDue km at which the oil change is due (last oil change km + interval).
 * @property kmLeft km until [kmDue]; zero or negative once it is reached.
 * @property kmUsed km driven since the last oil change, never negative.
 * @property percentUsed [kmUsed] as a rounded percentage of the interval (may exceed 100).
 * @property averageKmPerDay `null` until two usable km entries exist.
 * @property estimatedDate the day the km limit is expected to be reached.
 * @property timeLimitDate last oil change date + time limit, when a time limit is set.
 * @property dueDate the earlier of [estimatedDate] and [timeLimitDate].
 */
data class OilChangeItem(
    override val status: ItemStatus,
    override val daysLeft: Int,
    val reason: OilDueReason,
    val intervalKm: Int,
    val kmDue: Int,
    val kmLeft: Int,
    val kmUsed: Int,
    val percentUsed: Int,
    val averageKmPerDay: Double?,
    val estimatedDate: LocalDate?,
    val timeLimitDate: LocalDate?,
    val dueDate: LocalDate?,
) : TrackedItem {
    override val type: TrackedItemType get() = TrackedItemType.OIL_CHANGE
}

/** The current km: the highest km entry, or the last oil change km when there is none. */
fun currentKm(car: Car, entries: List<KmEntry>): Int =
    entries.maxOfOrNull { it.km } ?: car.lastOilChangeKm

/**
 * Average km per day over the entries from the [KM_AVERAGE_WINDOW_DAYS] days before the newest
 * entry: km driven between the oldest and newest of them ÷ days between them. `null` with fewer
 * than two such entries, when they are all on one day, or when no km was driven.
 */
fun averageKmPerDay(entries: List<KmEntry>): Double? {
    val newest = entries.maxByOrNull { it.date } ?: return null
    val windowStart = newest.date.minus(DatePeriod(days = KM_AVERAGE_WINDOW_DAYS))
    val recent = entries.filter { it.date >= windowStart }
    if (recent.size < 2) return null
    val first = recent.minWith(compareBy<KmEntry>({ it.date }, { it.km }))
    val last = recent.maxWith(compareBy<KmEntry>({ it.date }, { it.km }))
    val span = first.date.daysUntil(last.date)
    val driven = last.km.toLong() - first.km.toLong()
    if (span <= 0 || driven <= 0) return null
    return driven.toDouble() / span
}

/**
 * Due at last oil change km + interval, or at the time limit if one is set, whichever comes
 * first. The km date is estimated as today + km left ÷ average km per day.
 */
fun oilChange(car: Car, entries: List<KmEntry>, today: LocalDate): OilChangeItem {
    val current = currentKm(car, entries).toLong()
    val interval = car.oilChangeIntervalKm.toLong()
    val kmDue = car.lastOilChangeKm.toLong() + interval
    val kmLeft = kmDue - current
    val kmUsed = (current - car.lastOilChangeKm).coerceAtLeast(0)
    val percent = if (interval > 0) (kmUsed * 100.0 / interval).roundToInt() else 100
    val average = averageKmPerDay(entries)

    val estimateDays = if (average != null && kmLeft > 0) ceil(kmLeft / average) else null
    val estimated = estimateDays
        ?.takeIf { it <= MAX_ESTIMATE_DAYS }
        ?.let { today.plus(DatePeriod(days = it.toInt())) }
    val timeLimit = car.oilChangeTimeLimitMonths?.let { car.lastOilChangeDate.plus(DatePeriod(months = it)) }
    val due = listOfNotNull(estimated, timeLimit).minOrNull()

    val base = OilChangeItem(
        status = ItemStatus.OK,
        daysLeft = Int.MAX_VALUE,
        reason = OilDueReason.KM_ONLY,
        intervalKm = car.oilChangeIntervalKm,
        kmDue = kmDue.clampToInt(),
        kmLeft = kmLeft.clampToInt(),
        kmUsed = kmUsed.clampToInt(),
        percentUsed = percent,
        averageKmPerDay = average,
        estimatedDate = estimated,
        timeLimitDate = timeLimit,
        dueDate = due,
    )
    return when {
        kmLeft <= 0 -> base.copy(status = ItemStatus.OVERDUE, daysLeft = -1, reason = OilDueReason.KM_LIMIT_REACHED)
        due != null -> {
            val days = today.daysUntil(due)
            base.copy(
                status = statusForDaysLeft(days),
                daysLeft = days,
                reason = if (due == estimated) OilDueReason.ESTIMATE else OilDueReason.TIME_LIMIT,
            )
        }
        else -> base
    }
}

private fun Long.clampToInt(): Int = coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt()
