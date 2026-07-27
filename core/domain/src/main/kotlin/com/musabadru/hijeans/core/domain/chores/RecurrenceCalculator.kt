
package com.musabadru.hijeans.core.domain.chores

import java.time.LocalDate

object RecurrenceCalculator {

    fun nextDueDate(recurrence: Recurrence, completedOn: LocalDate): LocalDate = when (recurrence.type) {
        RecurrenceType.ONCE -> completedOn

        RecurrenceType.DAILY -> completedOn.plusDays(recurrence.interval.toLong().coerceAtLeast(1))

        RecurrenceType.WEEKLY -> if (recurrence.daysOfWeek.isEmpty()) {
            completedOn.plusWeeks(recurrence.interval.toLong().coerceAtLeast(1))
        } else {
            nextMatchingDayOfWeek(completedOn, recurrence.daysOfWeek)
        }

        RecurrenceType.MONTHLY -> {
            val next = completedOn.plusMonths(recurrence.interval.toLong().coerceAtLeast(1))
            val targetDay = (recurrence.dayOfMonth ?: completedOn.dayOfMonth)
                .coerceAtMost(next.lengthOfMonth())
            next.withDayOfMonth(targetDay)
        }

        RecurrenceType.CUSTOM_DAYS -> completedOn.plusDays(recurrence.interval.toLong().coerceAtLeast(1))
    }

    private fun nextMatchingDayOfWeek(
        from: LocalDate,
        days: Set<java.time.DayOfWeek>
    ): LocalDate {
        for (offset in 1..7) {
            val candidate = from.plusDays(offset.toLong())
            if (candidate.dayOfWeek in days) return candidate
        }
        return from.plusWeeks(1)
    }
}
