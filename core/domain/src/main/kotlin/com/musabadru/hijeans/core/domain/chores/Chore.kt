
package com.musabadru.hijeans.core.domain.chores

import java.time.Instant
import java.time.LocalDate

data class Chore(
    val id: Long = 0,
    val title: String,
    val notes: String = "",
    val iconKey: String,
    val areaId: Long,
    val recurrence: Recurrence,
    val difficulty: Difficulty,
    val nextDueOn: LocalDate,
    val isArchived: Boolean = false,
    val createdAt: Instant = Instant.now(),
    val sortIndex: Int = 0,
)
