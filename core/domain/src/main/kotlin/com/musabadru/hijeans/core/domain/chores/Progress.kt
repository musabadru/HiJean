
package com.musabadru.hijeans.core.domain.chores

import java.time.LocalDate

data class Progress(
    val totalXp: Int = 0,
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val lastGoalMetOn: LocalDate? = null,
    val freezesAvailable: Int = 0,
)
