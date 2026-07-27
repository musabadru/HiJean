
package com.musabadru.hijeans.core.domain.chores

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object StreakCalculator {

    const val MAX_FREEZES = 2

    /**
     * Advances the streak when the daily goal is met on [today]. A one-day gap since the
     * last goal-met day is bridged by a streak freeze if one is available; a larger gap
     * or no freeze resets the streak to 1.
     */
    fun advance(progress: Progress, today: LocalDate): Progress {
        if (progress.lastGoalMetOn == today) return progress

        val gapDays = progress.lastGoalMetOn?.let { ChronoUnit.DAYS.between(it, today) }

        val usesFreeze = gapDays == 2L && progress.freezesAvailable > 0

        val newStreak = when {
            gapDays == null -> 1
            gapDays == 1L -> progress.currentStreakDays + 1
            usesFreeze -> progress.currentStreakDays + 1
            else -> 1
        }

        return progress.copy(
            currentStreakDays = newStreak,
            longestStreakDays = maxOf(progress.longestStreakDays, newStreak),
            lastGoalMetOn = today,
            freezesAvailable = if (usesFreeze) progress.freezesAvailable - 1 else progress.freezesAvailable,
        )
    }

    /** Call at the end of a perfect week (goal met every day) to award a freeze, capped at [MAX_FREEZES]. */
    fun awardFreeze(progress: Progress): Progress =
        progress.copy(freezesAvailable = (progress.freezesAvailable + 1).coerceAtMost(MAX_FREEZES))

    /** True if the streak would break if the goal isn't met before [today] ends. */
    fun isStreakAtRisk(progress: Progress, today: LocalDate): Boolean {
        if (progress.currentStreakDays <= 0) return false
        if (progress.lastGoalMetOn == today) return false
        val gapDays = progress.lastGoalMetOn?.let { ChronoUnit.DAYS.between(it, today) } ?: return false
        return gapDays >= 1L
    }
}
