package com.hasancbngl.carreminderapp.core.domain.car

import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry

/** Everything stored for one car, taken before a change so the change can be undone. */
data class CarSnapshot(
    val car: Car,
    val kmEntries: List<KmEntry>,
    val historyRecords: List<HistoryRecord>,
)
