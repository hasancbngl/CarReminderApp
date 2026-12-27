package com.hasancbngl.carreminderapp.core.testing

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlin.time.Clock
import kotlin.time.Instant

/** The "today" of the design prototype. */
val PROTOTYPE_TODAY = LocalDate(2026, 12, 21)

val TEST_TIME_ZONE: TimeZone = TimeZone.of("Europe/Istanbul")

/** A clock that stays at [now] until a test moves it. */
class FixedClock(var now: Instant) : Clock {
    override fun now(): Instant = now

    companion object {
        fun at(date: LocalDate, time: LocalTime = LocalTime(12, 0), zone: TimeZone = TEST_TIME_ZONE) =
            FixedClock(date.atTime(time).toInstant(zone))
    }
}
