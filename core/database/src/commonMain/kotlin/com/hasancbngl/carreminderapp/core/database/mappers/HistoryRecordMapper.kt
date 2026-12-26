package com.hasancbngl.carreminderapp.core.database.mappers

import com.hasancbngl.carreminderapp.core.database.entity.HistoryRecordEntity
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType

fun HistoryRecordEntity.toHistoryRecord(): HistoryRecord = HistoryRecord(
    id = id,
    carId = carId,
    type = HistoryType.valueOf(type),
    date = date,
    km = km,
    note = note,
)

fun HistoryRecord.toHistoryRecordEntity(): HistoryRecordEntity = HistoryRecordEntity(
    id = id,
    carId = carId,
    type = type.name,
    date = date,
    km = km,
    note = note,
)
