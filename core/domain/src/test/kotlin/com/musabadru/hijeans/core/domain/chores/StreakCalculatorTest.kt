
package com.musabadru.hijeans.core.domain.chores

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {

    @Test
    fun `first goal met starts streak at 1`() {
        val result = StreakCalculator.advance(Progress(), LocalDate.of(2026, 1, 1))
        assertEquals(1, result.currentStreakDays)
        assertEquals(1, result.longestStreakDays)
    }

    @Test
    fun `consecutive day extends streak`() {
        val progress = Progress(currentStreakDays = 3, longestStreakDays = 3, lastGoalMetOn = LocalDate.of(2026, 1, 1))
        val result = StreakCalculator.advance(progress, LocalDate.of(2026, 1, 2))
        assertEquals(4, result.currentStreakDays)
        assertEquals(4, result.longestStreakDays)
    }

    @Test
    fun `same day is idempotent`() {
        val progress = Progress(currentStreakDays = 5, lastGoalMetOn = LocalDate.of(2026, 1, 1))
        val result = StreakCalculator.advance(progress, LocalDate.of(2026, 1, 1))
        assertEquals(progress, result)
    }

    @Test
    fun `one missed day without freeze resets streak`() {
        val progress = Progress(currentStreakDays = 5, longestStreakDays = 5, lastGoalMetOn = LocalDate.of(2026, 1, 1), freezesAvailable = 0)
        val result = StreakCalculator.advance(progress, LocalDate.of(2026, 1, 3))
        assertEquals(1, result.currentStreakDays)
        assertEquals(5, result.longestStreakDays) // longest is preserved
    }

    @Test
    fun `one missed day with freeze bridges the gap and consumes it`() {
        val progress = Progress(currentStreakDays = 5, longestStreakDays = 5, lastGoalMetOn = LocalDate.of(2026, 1, 1), freezesAvailable = 1)
        val result = StreakCalculator.advance(progress, LocalDate.of(2026, 1, 3))
        assertEquals(6, result.currentStreakDays)
        assertEquals(0, result.freezesAvailable)
    }

    @Test
    fun `multi-day gap resets streak even with a freeze available`() {
        val progress = Progress(currentStreakDays = 5, lastGoalMetOn = LocalDate.of(2026, 1, 1), freezesAvailable = 2)
        val result = StreakCalculator.advance(progress, LocalDate.of(2026, 1, 5))
        assertEquals(1, result.currentStreakDays)
        assertEquals(2, result.freezesAvailable) // freeze not consumed, gap too large
    }

    @Test
    fun `awardFreeze caps at max freezes`() {
        val progress = Progress(freezesAvailable = StreakCalculator.MAX_FREEZES)
        val result = StreakCalculator.awardFreeze(progress)
        assertEquals(StreakCalculator.MAX_FREEZES, result.freezesAvailable)
    }

    @Test
    fun `streak at risk detection`() {
        val progress = Progress(currentStreakDays = 3, lastGoalMetOn = LocalDate.of(2026, 1, 1))
        assertTrue(StreakCalculator.isStreakAtRisk(progress, LocalDate.of(2026, 1, 2)))
        assertFalse(StreakCalculator.isStreakAtRisk(progress, LocalDate.of(2026, 1, 1)))
        assertFalse(StreakCalculator.isStreakAtRisk(Progress(currentStreakDays = 0), LocalDate.of(2026, 1, 2)))
    }
}
