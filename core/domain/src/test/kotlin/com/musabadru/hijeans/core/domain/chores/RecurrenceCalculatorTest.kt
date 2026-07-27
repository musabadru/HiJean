
package com.musabadru.hijeans.core.domain.chores

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class RecurrenceCalculatorTest {

    @Test
    fun `daily recurrence advances by interval`() {
        val date = LocalDate.of(2026, 1, 1)
        val next = RecurrenceCalculator.nextDueDate(Recurrence(RecurrenceType.DAILY, interval = 3), date)
        assertEquals(LocalDate.of(2026, 1, 4), next)
    }

    @Test
    fun `weekly recurrence with no days just adds weeks`() {
        val date = LocalDate.of(2026, 1, 1)
        val next = RecurrenceCalculator.nextDueDate(Recurrence(RecurrenceType.WEEKLY, interval = 2), date)
        assertEquals(LocalDate.of(2026, 1, 15), next)
    }

    @Test
    fun `weekly recurrence with bitmask finds next matching day`() {
        // 2026-01-01 is a Thursday
        val date = LocalDate.of(2026, 1, 1)
        val next = RecurrenceCalculator.nextDueDate(
            Recurrence(RecurrenceType.WEEKLY, daysOfWeek = setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)),
            date
        )
        assertEquals(LocalDate.of(2026, 1, 2), next) // next Friday
    }

    @Test
    fun `weekly recurrence wraps to next week when no day matches`() {
        val date = LocalDate.of(2026, 1, 1) // Thursday
        val next = RecurrenceCalculator.nextDueDate(
            Recurrence(RecurrenceType.WEEKLY, daysOfWeek = setOf(DayOfWeek.THURSDAY)),
            date
        )
        assertEquals(LocalDate.of(2026, 1, 8), next)
    }

    @Test
    fun `monthly recurrence rolls over month-end correctly`() {
        // Jan 31 -> Feb has only 28 days in 2026 (not a leap year)
        val date = LocalDate.of(2026, 1, 31)
        val next = RecurrenceCalculator.nextDueDate(Recurrence(RecurrenceType.MONTHLY, dayOfMonth = 31), date)
        assertEquals(LocalDate.of(2026, 2, 28), next)
    }

    @Test
    fun `monthly recurrence keeps target day when it fits`() {
        val date = LocalDate.of(2026, 1, 15)
        val next = RecurrenceCalculator.nextDueDate(Recurrence(RecurrenceType.MONTHLY), date)
        assertEquals(LocalDate.of(2026, 2, 15), next)
    }

    @Test
    fun `once recurrence does not advance`() {
        val date = LocalDate.of(2026, 1, 1)
        val next = RecurrenceCalculator.nextDueDate(Recurrence.Once, date)
        assertEquals(date, next)
    }
}
