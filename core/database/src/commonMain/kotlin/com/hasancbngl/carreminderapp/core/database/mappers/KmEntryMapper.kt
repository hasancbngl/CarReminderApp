package com.hasancbngl.carreminderapp.core.database.mappers

import com.hasancbngl.carreminderapp.core.database.entity.KmEntryEntity
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry

fun KmEntryEntity.toKmEntry(): KmEntry = KmEntry(id = id, carId = carId, km = km, date = date)

fun KmEntry.toKmEntryEntity(): KmEntryEntity = KmEntryEntity(id = id, carId = carId, km = km, date = date)
