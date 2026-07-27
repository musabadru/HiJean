
package com.musabadru.hijeans.core.domain.chores

/**
 * Quadratic level curve: level N is reached at N*(N-1)/2 * [XP_STEP] total XP,
 * so each successive level takes one more [XP_STEP] chunk than the last.
 */
object LevelCurve {

    private const val XP_STEP = 50

    fun xpForLevel(level: Int): Int {
        val n = (level - 1).coerceAtLeast(0)
        return XP_STEP * n * (n + 1) / 2
    }

    fun levelFor(totalXp: Int): Int {
        var level = 1
        while (totalXp >= xpForLevel(level + 1)) level++
        return level
    }

    fun xpIntoCurrentLevel(totalXp: Int): Int = totalXp - xpForLevel(levelFor(totalXp))

    fun xpToNextLevel(totalXp: Int): Int = xpForLevel(levelFor(totalXp) + 1) - totalXp
}
