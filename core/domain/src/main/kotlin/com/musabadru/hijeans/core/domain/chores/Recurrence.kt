
package com.musabadru.hijeans.core.domain.chores

import java.time.DayOfWeek

enum class RecurrenceType {
    ONCE,
    DAILY,
    WEEKLY,
    MONTHLY,
    CUSTOM_DAYS
}

data class Recurrence(
    val type: RecurrenceType,
    val interval: Int = 1,
    val daysOfWeek: Set<DayOfWeek> = emptySet(),
    val dayOfMonth: Int? = null,
) {
    companion object {
        val Once = Recurrence(RecurrenceType.ONCE)
        val Daily = Recurrence(RecurrenceType.DAILY)
    }
}
