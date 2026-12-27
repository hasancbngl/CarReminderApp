package com.hasancbngl.carreminderapp.core.domain.tracking

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.plus

/** The first MTV payment date (31 January or 31 July) on or after [from]. */
fun nextMtvDate(from: LocalDate): LocalDate {
    val january = LocalDate(from.year, Month.JANUARY, 31)
    val july = LocalDate(from.year, Month.JULY, 31)
    return when {
        from <= january -> january
        from <= july -> july
        else -> LocalDate(from.year + 1, Month.JANUARY, 31)
    }
}

/** The MTV half after [due]: 31 July after 31 January and 31 January after 31 July. */
fun mtvDateAfter(due: LocalDate): LocalDate = nextMtvDate(due.plus(DatePeriod(days = 1)))

/** `true` for the January half, `false` for the July half. */
fun isJanuaryMtv(due: LocalDate): Boolean = due.month <= Month.JUNE
