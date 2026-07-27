
package com.musabadru.hijeans.core.data.chores

import com.musabadru.hijeans.core.domain.chores.Chore
import com.musabadru.hijeans.core.domain.chores.ChoreArea
import com.musabadru.hijeans.core.domain.chores.Completion
import com.musabadru.hijeans.core.domain.chores.Difficulty
import com.musabadru.hijeans.core.domain.chores.Progress
import com.musabadru.hijeans.core.domain.chores.Recurrence
import com.musabadru.hijeans.core.domain.chores.RecurrenceType
import java.time.DayOfWeek

internal fun ChoreEntity.toDomain(): Chore = Chore(
    id = id,
    title = title,
    notes = notes,
    iconKey = iconKey,
    areaId = areaId,
    recurrence = Recurrence(
        type = RecurrenceType.valueOf(recurrenceType),
        interval = recurrenceInterval,
        daysOfWeek = recurrenceDaysOfWeek
            .takeIf { it.isNotEmpty() }
            ?.split(",")
            ?.map { DayOfWeek.valueOf(it) }
            ?.toSet()
            ?: emptySet(),
        dayOfMonth = recurrenceDayOfMonth,
    ),
    difficulty = Difficulty.valueOf(difficulty),
    nextDueOn = nextDueOn,
    isArchived = isArchived,
    createdAt = createdAt,
    sortIndex = sortIndex,
)

internal fun Chore.toEntity(): ChoreEntity = ChoreEntity(
    id = id,
    title = title,
    notes = notes,
    iconKey = iconKey,
    areaId = areaId,
    recurrenceType = recurrence.type.name,
    recurrenceInterval = recurrence.interval,
    recurrenceDaysOfWeek = recurrence.daysOfWeek.joinToString(",") { it.name },
    recurrenceDayOfMonth = recurrence.dayOfMonth,
    difficulty = difficulty.name,
    nextDueOn = nextDueOn,
    isArchived = isArchived,
    createdAt = createdAt,
    sortIndex = sortIndex,
)

internal fun AreaEntity.toDomain(): ChoreArea = ChoreArea(
    id = id,
    name = name,
    iconKey = iconKey,
    colorSeed = colorSeed,
)

internal fun ChoreArea.toEntity(): AreaEntity = AreaEntity(
    id = id,
    name = name,
    iconKey = iconKey,
    colorSeed = colorSeed,
)

internal fun CompletionEntity.toDomain(): Completion = Completion(
    id = id,
    choreId = choreId,
    completedAt = completedAt,
    dueOn = dueOn,
    xpAwarded = xpAwarded,
)

internal fun Completion.toEntity(): CompletionEntity = CompletionEntity(
    id = id,
    choreId = choreId,
    completedAt = completedAt,
    dueOn = dueOn,
    xpAwarded = xpAwarded,
)

internal fun ProgressEntity.toDomain(): Progress = Progress(
    totalXp = totalXp,
    currentStreakDays = currentStreakDays,
    longestStreakDays = longestStreakDays,
    lastGoalMetOn = lastGoalMetOn,
    freezesAvailable = freezesAvailable,
)

internal fun Progress.toEntity(): ProgressEntity = ProgressEntity(
    totalXp = totalXp,
    currentStreakDays = currentStreakDays,
    longestStreakDays = longestStreakDays,
    lastGoalMetOn = lastGoalMetOn,
    freezesAvailable = freezesAvailable,
)
