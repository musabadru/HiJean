
package com.musabadru.hijeans.core.domain.chores

import org.junit.Assert.assertEquals
import org.junit.Test

class LevelCurveTest {

    @Test
    fun `level 1 starts at zero xp`() {
        assertEquals(0, LevelCurve.xpForLevel(1))
        assertEquals(1, LevelCurve.levelFor(0))
    }

    @Test
    fun `levelFor matches xpForLevel boundaries`() {
        val level5Xp = LevelCurve.xpForLevel(5)
        assertEquals(5, LevelCurve.levelFor(level5Xp))
        assertEquals(4, LevelCurve.levelFor(level5Xp - 1))
    }

    @Test
    fun `xpToNextLevel decreases as xp approaches the boundary`() {
        val level3Xp = LevelCurve.xpForLevel(3)
        val level4Xp = LevelCurve.xpForLevel(4)
        assertEquals(level4Xp - level3Xp, LevelCurve.xpToNextLevel(level3Xp))
        assertEquals(1, LevelCurve.xpToNextLevel(level4Xp - 1))
    }

    @Test
    fun `xpIntoCurrentLevel is zero right at a level boundary`() {
        val level3Xp = LevelCurve.xpForLevel(3)
        assertEquals(0, LevelCurve.xpIntoCurrentLevel(level3Xp))
    }
}
