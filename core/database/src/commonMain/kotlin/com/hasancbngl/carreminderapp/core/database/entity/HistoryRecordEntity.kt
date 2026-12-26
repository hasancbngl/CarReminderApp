package com.hasancbngl.carreminderapp.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "history_records",
    foreignKeys = [
        ForeignKey(
            entity = CarEntity::class,
            parentColumns = ["id"],
            childColumns = ["carId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("carId")],
)
data class HistoryRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val carId: Long,
    /** Name of a `HistoryType` constant. Stored as text so renaming the Kotlin enum needs a migration. */
    val type: String,
    val date: LocalDate,
    val km: Int?,
    val note: String?,
)
