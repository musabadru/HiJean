
package com.musabadru.hijeans.core.settings.domain

import com.musabadru.hijeans.core.domain.model.ColorModel
import com.musabadru.hijeans.core.domain.model.SystemBarsVisibility
import com.musabadru.hijeans.core.settings.domain.model.ColorHarmonizer
import com.musabadru.hijeans.core.settings.domain.model.DomainFontFamily
import com.musabadru.hijeans.core.settings.domain.model.NightMode
import com.musabadru.hijeans.core.settings.domain.model.ShapeType
import com.musabadru.hijeans.core.settings.domain.model.SliderType
import com.musabadru.hijeans.core.settings.domain.model.SwitchType

interface SettingsInteractor {

    suspend fun setEmojisCount(count: Int)

    suspend fun setEmoji(emoji: Int)

    suspend fun setColorTuple(colorTuple: String)

    suspend fun setColorTuples(colorTuples: String)

    suspend fun toggleDynamicColors()

    suspend fun toggleAmoledMode()

    suspend fun setNightMode(nightMode: NightMode)

    suspend fun toggleUseRandomEmojis()

    suspend fun toggleUseAnimatedEmojis()

    suspend fun toggleUseEmojiAsPrimaryColor()

    suspend fun toggleRecentColor(color: ColorModel, forceExclude: Boolean = false)

    suspend fun toggleFavoriteColor(color: ColorModel, forceExclude: Boolean = true)

    suspend fun clearRecentColors()

    suspend fun updateFavoriteColors(colors: List<ColorModel>)

    suspend fun setThemeStyle(value: Int)

    suspend fun setThemeContrast(value: Double)

    suspend fun toggleInvertColors()

    suspend fun setFont(font: DomainFontFamily)

    suspend fun setFontScale(scale: Float)

    suspend fun setCustomFonts(fonts: List<DomainFontFamily.Custom>)

    suspend fun importCustomFont(uri: String): DomainFontFamily.Custom?

    suspend fun removeCustomFont(font: DomainFontFamily.Custom)

    suspend fun setVibrationStrength(strength: Int)

    suspend fun toggleConfettiEnabled()

    suspend fun setConfettiType(type: Int)

    suspend fun setConfettiHarmonizer(colorHarmonizer: ColorHarmonizer)

    suspend fun setConfettiHarmonizationLevel(level: Float)

    suspend fun setIconShape(iconShape: Int)

    suspend fun setShapesType(shapeType: ShapeType)

    suspend fun setSliderType(type: SliderType)

    suspend fun setSwitchType(type: SwitchType)

    suspend fun setDragHandleWidth(width: Int)

    suspend fun toggleDrawContainerShadows()

    suspend fun toggleDrawButtonShadows()

    suspend fun toggleDrawSliderShadows()

    suspend fun toggleDrawSwitchShadows()

    suspend fun toggleDrawFabShadows()

    suspend fun toggleDrawAppBarShadows()

    suspend fun toggleIsCenterAlignDialogButtons()

    suspend fun setMotionDurationScale(scale: Float)

    suspend fun setSystemBarsVisibility(systemBarsVisibility: SystemBarsVisibility)

    suspend fun toggleIsSystemBarsVisibleBySwipe()

    suspend fun toggleAllowCrashlytics()

    suspend fun toggleAllowAnalytics()

    suspend fun toggleSecureMode()

    suspend fun setMainScreenTitle(title: String)

    suspend fun registerAppOpen()

    // Chores-specific
    suspend fun setDailyGoalXp(xp: Int)

    suspend fun toggleReminderEnabled()

    suspend fun setReminderTime(hour: Int, minute: Int)

    suspend fun toggleStreakAlertsEnabled()

    suspend fun setHasRequestedNotificationPermission()

    suspend fun createBackupFile(): ByteArray

    suspend fun restoreFromBackupFile(
        backupFileUri: String,
        onSuccess: () -> Unit,
        onFailure: (Throwable) -> Unit,
    )

    suspend fun resetSettings()

    fun createBackupFilename(): String

    fun isInstalledFromPlayStore(): Boolean
}
