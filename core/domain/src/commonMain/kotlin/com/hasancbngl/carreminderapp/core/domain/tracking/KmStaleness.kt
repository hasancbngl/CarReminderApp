package com.hasancbngl.carreminderapp.core.domain.tracking

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/** The app asks "What's your km now?" when the last km entry is older than this. */
const val KM_PROMPT_DAYS = 14

/** `true` when the last km entry on [lastEntryDate] is more than [KM_PROMPT_DAYS] days old. */
fun isKmStale(lastEntryDate: LocalDate, today: LocalDate): Boolean =
    lastEntryDate.daysUntil(today) > KM_PROMPT_DAYS
