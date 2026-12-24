package com.hasancbngl.carreminderapp.core.designsystem.picker

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.number
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSTimeZone

/**
 * Gregorian calendar used both by the picker and for converting its value, so a device set to
 * another calendar system (Buddhist, Japanese, …) still round-trips the same day.
 */
internal fun pickerCalendar(timeZone: NSTimeZone): NSCalendar =
    NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian).apply { this.timeZone = timeZone }

/** Noon of that day: midnight doesn't exist on some DST-change days, noon always does. */
internal fun LocalDate.toNSDate(calendar: NSCalendar): NSDate {
    val components = NSDateComponents().apply {
        year = this@toNSDate.year.toLong()
        month = this@toNSDate.month.number.toLong()
        day = this@toNSDate.day.toLong()
        hour = 12
    }
    return requireNotNull(calendar.dateFromComponents(components)) { "Invalid date $this" }
}

internal fun NSDate.toLocalDate(calendar: NSCalendar): LocalDate {
    val c = calendar.components(NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay, fromDate = this)
    return LocalDate(c.year.toInt(), c.month.toInt(), c.day.toInt())
}

/**
 * That wall-clock time on a fixed reference day (15 Jan 2001, no DST change anywhere), so the
 * result never depends on today's date. Only hour and minute are read back.
 */
internal fun LocalTime.toNSDate(calendar: NSCalendar): NSDate {
    val components = NSDateComponents().apply {
        year = 2001
        month = 1
        day = 15
        hour = this@toNSDate.hour.toLong()
        minute = this@toNSDate.minute.toLong()
    }
    return requireNotNull(calendar.dateFromComponents(components)) { "Invalid time $this" }
}

internal fun NSDate.toLocalTime(calendar: NSCalendar): LocalTime {
    val c = calendar.components(NSCalendarUnitHour or NSCalendarUnitMinute, fromDate = this)
    return LocalTime(c.hour.toInt(), c.minute.toInt())
}
