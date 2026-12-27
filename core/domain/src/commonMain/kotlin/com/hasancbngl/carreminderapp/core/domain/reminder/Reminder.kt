package com.hasancbngl.carreminderapp.core.domain.reminder

import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

/** Reminders go out this many days before a due date. */
val REMINDER_DAYS_BEFORE = listOf(14, 7, 3)

/** The oil km alert fires at this share of the oil change interval. */
const val OIL_ALERT_PERCENT = 90

/** One local notification to schedule. [key] is stable across reschedules. */
data class PlannedReminder(
    val key: String,
    val fireAt: Instant,
    val content: ReminderContent,
)

sealed interface ReminderContent {
    /** "Insurance due in 7 days" / "34 ABC 123 · Fiat Egea ends on 14 Mar 2027." */
    data class ItemDue(
        val carId: Long,
        val plate: String,
        val name: String,
        val type: TrackedItemType,
        val isJanuaryMtv: Boolean,
        val dueDate: LocalDate,
        val daysBefore: Int,
    ) : ReminderContent

    /** "Oil change soon" / "34 ABC 123 is at 9,000 / 10,000 km since its last oil change." */
    data class OilKm(
        val carId: Long,
        val plate: String,
        val kmUsed: Int,
        val intervalKm: Int,
    ) : ReminderContent

    /** "What's your km now?" for all cars; [carId] is set when there is only one car. */
    data class KmPrompt(val carId: Long?) : ReminderContent
}
