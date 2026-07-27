
package com.musabadru.hijeans.core.domain.chores

import java.time.Instant
import java.time.LocalDate

data class Completion(
    val id: Long = 0,
    val choreId: Long,
    val completedAt: Instant,
    val dueOn: LocalDate,
    val xpAwarded: Int,
)
