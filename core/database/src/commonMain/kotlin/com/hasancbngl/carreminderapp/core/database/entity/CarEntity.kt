package com.hasancbngl.carreminderapp.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "cars",
    indices = [Index(value = ["plate"], unique = true)],
)
data class CarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Normalized plate, unique across cars. */
    val plate: String,
    val name: String,
    val insuranceEndDate: LocalDate,
    val kaskoEndDate: LocalDate?,
    val nextInspectionDate: LocalDate,
    /** 1 or 2. */
    val inspectionIntervalYears: Int,
    val oilChangeIntervalKm: Int,
    val oilChangeTimeLimitMonths: Int?,
    val lastOilChangeKm: Int,
    val lastOilChangeDate: LocalDate,
    val isMtvEnabled: Boolean,
    /** Next unpaid MTV half; `null` while MTV is off. */
    val mtvNextDueDate: LocalDate?,
)
