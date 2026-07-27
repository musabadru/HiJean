
package com.musabadru.hijeans.core.data.chores

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate

@Entity(tableName = "areas")
data class AreaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String,
    val colorSeed: Int,
)

@Entity(
    tableName = "chores",
    foreignKeys = [
        ForeignKey(
            entity = AreaEntity::class,
            parentColumns = ["id"],
            childColumns = ["areaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("areaId")]
)
data class ChoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String,
    val iconKey: String,
    val areaId: Long,
    val recurrenceType: String,
    val recurrenceInterval: Int,
    val recurrenceDaysOfWeek: String,
    val recurrenceDayOfMonth: Int?,
    val difficulty: String,
    val nextDueOn: LocalDate,
    val isArchived: Boolean,
    val createdAt: Instant,
    val sortIndex: Int,
)

@Entity(
    tableName = "completions",
    foreignKeys = [
        ForeignKey(
            entity = ChoreEntity::class,
            parentColumns = ["id"],
            childColumns = ["choreId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("choreId"), Index("completedAt")]
)
data class CompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val choreId: Long,
    val completedAt: Instant,
    val dueOn: LocalDate,
    val xpAwarded: Int,
)

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val totalXp: Int,
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val lastGoalMetOn: LocalDate?,
    val freezesAvailable: Int,
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}
