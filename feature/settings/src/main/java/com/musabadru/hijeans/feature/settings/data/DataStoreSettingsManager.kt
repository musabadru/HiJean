
package com.musabadru.hijeans.feature.settings.data

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.core.DataStore
import com.musabadru.hijeans.core.domain.model.ColorModel
import com.musabadru.hijeans.core.domain.model.SystemBarsVisibility
import com.musabadru.hijeans.core.settings.domain.SettingsManager
import com.musabadru.hijeans.core.settings.domain.model.ColorHarmonizer
import com.musabadru.hijeans.core.settings.domain.model.DomainFontFamily
import com.musabadru.hijeans.core.settings.domain.model.NightMode
import com.musabadru.hijeans.core.settings.domain.model.SettingsState
import com.musabadru.hijeans.core.settings.domain.model.ShapeType
import com.musabadru.hijeans.core.settings.domain.model.SliderType
import com.musabadru.hijeans.core.settings.domain.model.SwitchType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

private object Keys {
    val NIGHT_MODE = intPreferencesKey("night_mode")
    val DYNAMIC_COLORS = booleanPreferencesKey("dynamic_colors")
    val AMOLED_MODE = booleanPreferencesKey("amoled_mode")
    val APP_COLOR_TUPLE = stringPreferencesKey("app_color_tuple")
    val COLOR_TUPLE_LIST = stringPreferencesKey("color_tuple_list")
    val SELECTED_EMOJI = intPreferencesKey("selected_emoji")
    val EMOJIS_COUNT = intPreferencesKey("emojis_count")
    val USE_RANDOM_EMOJIS = booleanPreferencesKey("use_random_emojis")
    val USE_ANIMATED_EMOJIS = booleanPreferencesKey("use_animated_emojis")
    val USE_EMOJI_AS_PRIMARY_COLOR = booleanPreferencesKey("use_emoji_as_primary_color")
    val FAVORITE_COLORS = stringSetPreferencesKey("favorite_colors")
    val RECENT_COLORS = stringSetPreferencesKey("recent_colors")
    val THEME_CONTRAST = floatPreferencesKey("theme_contrast")
    val THEME_STYLE = intPreferencesKey("theme_style")
    val INVERT_THEME_COLORS = booleanPreferencesKey("invert_theme_colors")
    val FONT = stringPreferencesKey("font")
    val FONT_SCALE = floatPreferencesKey("font_scale")
    val CUSTOM_FONTS = stringSetPreferencesKey("custom_fonts")
    val HAPTICS_STRENGTH = intPreferencesKey("haptics_strength")
    val CONFETTI_ENABLED = booleanPreferencesKey("confetti_enabled")
    val CONFETTI_TYPE = intPreferencesKey("confetti_type")
    val CONFETTI_HARMONIZER = intPreferencesKey("confetti_harmonizer")
    val CONFETTI_HARMONIZATION_LEVEL = floatPreferencesKey("confetti_harmonization_level")
    val ICON_SHAPE = intPreferencesKey("icon_shape")
    val SHAPE_TYPE_ORDINAL = intPreferencesKey("shape_type_ordinal")
    val SHAPE_TYPE_STRENGTH = floatPreferencesKey("shape_type_strength")
    val SLIDER_TYPE = intPreferencesKey("slider_type")
    val SWITCH_TYPE = intPreferencesKey("switch_type")
    val DRAG_HANDLE_WIDTH = intPreferencesKey("drag_handle_width")
    val DRAW_CONTAINER_SHADOWS = booleanPreferencesKey("draw_container_shadows")
    val DRAW_BUTTON_SHADOWS = booleanPreferencesKey("draw_button_shadows")
    val DRAW_SLIDER_SHADOWS = booleanPreferencesKey("draw_slider_shadows")
    val DRAW_SWITCH_SHADOWS = booleanPreferencesKey("draw_switch_shadows")
    val DRAW_FAB_SHADOWS = booleanPreferencesKey("draw_fab_shadows")
    val DRAW_APP_BAR_SHADOWS = booleanPreferencesKey("draw_app_bar_shadows")
    val CENTER_ALIGN_DIALOG_BUTTONS = booleanPreferencesKey("center_align_dialog_buttons")
    val MOTION_DURATION_SCALE = floatPreferencesKey("motion_duration_scale")
    val SYSTEM_BARS_VISIBILITY = intPreferencesKey("system_bars_visibility")
    val SYSTEM_BARS_VISIBLE_BY_SWIPE = booleanPreferencesKey("system_bars_visible_by_swipe")
    val ALLOW_COLLECT_CRASHLYTICS = booleanPreferencesKey("allow_collect_crashlytics")
    val ALLOW_COLLECT_ANALYTICS = booleanPreferencesKey("allow_collect_analytics")
    val SECURE_MODE = booleanPreferencesKey("secure_mode")
    val APP_OPEN_COUNT = intPreferencesKey("app_open_count")
    val MAIN_SCREEN_TITLE = stringPreferencesKey("main_screen_title")
    val DAILY_GOAL_XP = intPreferencesKey("daily_goal_xp")
    val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
    val REMINDER_HOUR = intPreferencesKey("reminder_hour")
    val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    val STREAK_ALERTS_ENABLED = booleanPreferencesKey("streak_alerts_enabled")
    val NOTIFICATION_PERMISSION_REQUESTED = booleanPreferencesKey("notification_permission_requested")
}

@Singleton
internal class DataStoreSettingsManager @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val appScope: com.musabadru.hijeans.core.domain.coroutines.AppScope,
) : SettingsManager {

    override val settingsState: StateFlow<SettingsState> =
        dataStore.data
            .map { it.toSettingsState() }
            .stateIn(
                scope = appScope,
                started = SharingStarted.Eagerly,
                initialValue = SettingsState.Default
            )

    override suspend fun getSettingsState(): SettingsState =
        dataStore.data.first().toSettingsState()

    private fun Preferences.toSettingsState(): SettingsState {
        val d = SettingsState.Default
        return SettingsState(
            nightMode = NightMode.fromOrdinal(this[Keys.NIGHT_MODE]) ?: d.nightMode,
            isDynamicColors = this[Keys.DYNAMIC_COLORS] ?: d.isDynamicColors,
            isAmoledMode = this[Keys.AMOLED_MODE] ?: d.isAmoledMode,
            appColorTuple = this[Keys.APP_COLOR_TUPLE] ?: d.appColorTuple,
            colorTupleList = this[Keys.COLOR_TUPLE_LIST],
            selectedEmoji = this[Keys.SELECTED_EMOJI],
            emojisCount = this[Keys.EMOJIS_COUNT] ?: d.emojisCount,
            useRandomEmojis = this[Keys.USE_RANDOM_EMOJIS] ?: d.useRandomEmojis,
            useAnimatedEmojis = this[Keys.USE_ANIMATED_EMOJIS] ?: d.useAnimatedEmojis,
            useEmojiAsPrimaryColor = this[Keys.USE_EMOJI_AS_PRIMARY_COLOR]
                ?: d.useEmojiAsPrimaryColor,
            favoriteColors = (this[Keys.FAVORITE_COLORS] ?: emptySet())
                .mapNotNull { it.toIntOrNull()?.let(::ColorModel) },
            recentColors = (this[Keys.RECENT_COLORS] ?: emptySet())
                .mapNotNull { it.toIntOrNull()?.let(::ColorModel) },
            themeContrastLevel = this[Keys.THEME_CONTRAST]?.toDouble() ?: d.themeContrastLevel,
            themeStyle = this[Keys.THEME_STYLE] ?: d.themeStyle,
            isInvertThemeColors = this[Keys.INVERT_THEME_COLORS] ?: d.isInvertThemeColors,
            font = this[Keys.FONT]?.let(DomainFontFamily::fromString) ?: d.font,
            fontScale = this[Keys.FONT_SCALE] ?: d.fontScale,
            customFonts = (this[Keys.CUSTOM_FONTS] ?: emptySet())
                .mapNotNull { DomainFontFamily.fromString(it) as? DomainFontFamily.Custom },
            hapticsStrength = this[Keys.HAPTICS_STRENGTH] ?: d.hapticsStrength,
            isConfettiEnabled = this[Keys.CONFETTI_ENABLED] ?: d.isConfettiEnabled,
            confettiType = this[Keys.CONFETTI_TYPE] ?: d.confettiType,
            confettiColorHarmonizer = this[Keys.CONFETTI_HARMONIZER]
                ?.let(ColorHarmonizer::fromInt) ?: d.confettiColorHarmonizer,
            confettiHarmonizationLevel = this[Keys.CONFETTI_HARMONIZATION_LEVEL]
                ?: d.confettiHarmonizationLevel,
            iconShape = this[Keys.ICON_SHAPE],
            shapesType = this[Keys.SHAPE_TYPE_ORDINAL]?.let { ordinal ->
                ShapeType.entries.getOrNull(ordinal)
                    ?.copy(strength = this[Keys.SHAPE_TYPE_STRENGTH] ?: 1f)
            } ?: d.shapesType,
            sliderType = this[Keys.SLIDER_TYPE]?.let(SliderType::fromInt) ?: d.sliderType,
            switchType = this[Keys.SWITCH_TYPE]?.let(SwitchType::fromInt) ?: d.switchType,
            dragHandleWidth = this[Keys.DRAG_HANDLE_WIDTH] ?: d.dragHandleWidth,
            drawContainerShadows = this[Keys.DRAW_CONTAINER_SHADOWS] ?: d.drawContainerShadows,
            drawButtonShadows = this[Keys.DRAW_BUTTON_SHADOWS] ?: d.drawButtonShadows,
            drawSliderShadows = this[Keys.DRAW_SLIDER_SHADOWS] ?: d.drawSliderShadows,
            drawSwitchShadows = this[Keys.DRAW_SWITCH_SHADOWS] ?: d.drawSwitchShadows,
            drawFabShadows = this[Keys.DRAW_FAB_SHADOWS] ?: d.drawFabShadows,
            drawAppBarShadows = this[Keys.DRAW_APP_BAR_SHADOWS] ?: d.drawAppBarShadows,
            isCenterAlignDialogButtons = this[Keys.CENTER_ALIGN_DIALOG_BUTTONS]
                ?: d.isCenterAlignDialogButtons,
            motionDurationScale = this[Keys.MOTION_DURATION_SCALE] ?: d.motionDurationScale,
            systemBarsVisibility = this[Keys.SYSTEM_BARS_VISIBILITY]
                ?.let { SystemBarsVisibility.entries.getOrNull(it) } ?: d.systemBarsVisibility,
            isSystemBarsVisibleBySwipe = this[Keys.SYSTEM_BARS_VISIBLE_BY_SWIPE]
                ?: d.isSystemBarsVisibleBySwipe,
            allowCollectCrashlytics = this[Keys.ALLOW_COLLECT_CRASHLYTICS]
                ?: d.allowCollectCrashlytics,
            allowCollectAnalytics = this[Keys.ALLOW_COLLECT_ANALYTICS] ?: d.allowCollectAnalytics,
            isSecureMode = this[Keys.SECURE_MODE] ?: d.isSecureMode,
            appOpenCount = this[Keys.APP_OPEN_COUNT] ?: d.appOpenCount,
            mainScreenTitle = this[Keys.MAIN_SCREEN_TITLE] ?: d.mainScreenTitle,
            borderWidth = d.borderWidth,
            isCompactSelectorsLayout = d.isCompactSelectorsLayout,
            shapeByInteractionThrottle = d.shapeByInteractionThrottle,
            allowChangeColorByImage = d.allowChangeColorByImage,
            flingType = d.flingType,
            dailyGoalXp = this[Keys.DAILY_GOAL_XP] ?: d.dailyGoalXp,
            reminderEnabled = this[Keys.REMINDER_ENABLED] ?: d.reminderEnabled,
            reminderHour = this[Keys.REMINDER_HOUR] ?: d.reminderHour,
            reminderMinute = this[Keys.REMINDER_MINUTE] ?: d.reminderMinute,
            streakAlertsEnabled = this[Keys.STREAK_ALERTS_ENABLED] ?: d.streakAlertsEnabled,
            hasRequestedNotificationPermission = this[Keys.NOTIFICATION_PERMISSION_REQUESTED]
                ?: d.hasRequestedNotificationPermission,
        )
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        dataStore.edit { block(it) }
    }

    override suspend fun setEmojisCount(count: Int) = edit { it[Keys.EMOJIS_COUNT] = count }

    override suspend fun setEmoji(emoji: Int) = edit { it[Keys.SELECTED_EMOJI] = emoji }

    override suspend fun setColorTuple(colorTuple: String) =
        edit { it[Keys.APP_COLOR_TUPLE] = colorTuple }

    override suspend fun setColorTuples(colorTuples: String) =
        edit { it[Keys.COLOR_TUPLE_LIST] = colorTuples }

    override suspend fun toggleDynamicColors() = edit {
        it[Keys.DYNAMIC_COLORS] = !(it[Keys.DYNAMIC_COLORS] ?: SettingsState.Default.isDynamicColors)
    }

    override suspend fun toggleAmoledMode() = edit {
        it[Keys.AMOLED_MODE] = !(it[Keys.AMOLED_MODE] ?: SettingsState.Default.isAmoledMode)
    }

    override suspend fun setNightMode(nightMode: NightMode) =
        edit { it[Keys.NIGHT_MODE] = nightMode.ordinal }

    override suspend fun toggleUseRandomEmojis() = edit {
        it[Keys.USE_RANDOM_EMOJIS] =
            !(it[Keys.USE_RANDOM_EMOJIS] ?: SettingsState.Default.useRandomEmojis)
    }

    override suspend fun toggleUseAnimatedEmojis() = edit {
        it[Keys.USE_ANIMATED_EMOJIS] =
            !(it[Keys.USE_ANIMATED_EMOJIS] ?: SettingsState.Default.useAnimatedEmojis)
    }

    override suspend fun toggleUseEmojiAsPrimaryColor() = edit {
        it[Keys.USE_EMOJI_AS_PRIMARY_COLOR] =
            !(it[Keys.USE_EMOJI_AS_PRIMARY_COLOR] ?: SettingsState.Default.useEmojiAsPrimaryColor)
    }

    override suspend fun toggleRecentColor(color: ColorModel, forceExclude: Boolean) = edit {
        val current = (it[Keys.RECENT_COLORS] ?: emptySet()).toMutableSet()
        val key = color.colorInt.toString()
        if (forceExclude || key in current) current.remove(key) else current.add(key)
        it[Keys.RECENT_COLORS] = current
    }

    override suspend fun toggleFavoriteColor(color: ColorModel, forceExclude: Boolean) = edit {
        val current = (it[Keys.FAVORITE_COLORS] ?: emptySet()).toMutableSet()
        val key = color.colorInt.toString()
        if (forceExclude && key in current) current.remove(key) else current.add(key)
        it[Keys.FAVORITE_COLORS] = current
    }

    override suspend fun clearRecentColors() = edit { it[Keys.RECENT_COLORS] = emptySet() }

    override suspend fun updateFavoriteColors(colors: List<ColorModel>) = edit {
        it[Keys.FAVORITE_COLORS] = colors.map { c -> c.colorInt.toString() }.toSet()
    }

    override suspend fun setThemeStyle(value: Int) = edit { it[Keys.THEME_STYLE] = value }

    override suspend fun setThemeContrast(value: Double) =
        edit { it[Keys.THEME_CONTRAST] = value.toFloat() }

    override suspend fun toggleInvertColors() = edit {
        it[Keys.INVERT_THEME_COLORS] =
            !(it[Keys.INVERT_THEME_COLORS] ?: SettingsState.Default.isInvertThemeColors)
    }

    override suspend fun setFont(font: DomainFontFamily) =
        edit { it[Keys.FONT] = font.asString() }

    override suspend fun setFontScale(scale: Float) = edit { it[Keys.FONT_SCALE] = scale }

    override suspend fun setCustomFonts(fonts: List<DomainFontFamily.Custom>) = edit {
        it[Keys.CUSTOM_FONTS] = fonts.map { f -> f.asString() }.toSet()
    }

    override suspend fun importCustomFont(uri: String): DomainFontFamily.Custom? = null

    override suspend fun removeCustomFont(font: DomainFontFamily.Custom) = edit {
        val current = (it[Keys.CUSTOM_FONTS] ?: emptySet()).toMutableSet()
        current.remove(font.asString())
        it[Keys.CUSTOM_FONTS] = current
    }

    override suspend fun setVibrationStrength(strength: Int) =
        edit { it[Keys.HAPTICS_STRENGTH] = strength }

    override suspend fun toggleConfettiEnabled() = edit {
        it[Keys.CONFETTI_ENABLED] =
            !(it[Keys.CONFETTI_ENABLED] ?: SettingsState.Default.isConfettiEnabled)
    }

    override suspend fun setConfettiType(type: Int) = edit { it[Keys.CONFETTI_TYPE] = type }

    override suspend fun setConfettiHarmonizer(colorHarmonizer: ColorHarmonizer) =
        edit { it[Keys.CONFETTI_HARMONIZER] = colorHarmonizer.ordinal }

    override suspend fun setConfettiHarmonizationLevel(level: Float) =
        edit { it[Keys.CONFETTI_HARMONIZATION_LEVEL] = level }

    override suspend fun setIconShape(iconShape: Int) = edit { it[Keys.ICON_SHAPE] = iconShape }

    override suspend fun setShapesType(shapeType: ShapeType) = edit {
        it[Keys.SHAPE_TYPE_ORDINAL] = shapeType.ordinal
        it[Keys.SHAPE_TYPE_STRENGTH] = shapeType.strength
    }

    override suspend fun setSliderType(type: SliderType) =
        edit { it[Keys.SLIDER_TYPE] = type.ordinal }

    override suspend fun setSwitchType(type: SwitchType) =
        edit { it[Keys.SWITCH_TYPE] = type.ordinal }

    override suspend fun setDragHandleWidth(width: Int) =
        edit { it[Keys.DRAG_HANDLE_WIDTH] = width }

    override suspend fun toggleDrawContainerShadows() = edit {
        it[Keys.DRAW_CONTAINER_SHADOWS] =
            !(it[Keys.DRAW_CONTAINER_SHADOWS] ?: SettingsState.Default.drawContainerShadows)
    }

    override suspend fun toggleDrawButtonShadows() = edit {
        it[Keys.DRAW_BUTTON_SHADOWS] =
            !(it[Keys.DRAW_BUTTON_SHADOWS] ?: SettingsState.Default.drawButtonShadows)
    }

    override suspend fun toggleDrawSliderShadows() = edit {
        it[Keys.DRAW_SLIDER_SHADOWS] =
            !(it[Keys.DRAW_SLIDER_SHADOWS] ?: SettingsState.Default.drawSliderShadows)
    }

    override suspend fun toggleDrawSwitchShadows() = edit {
        it[Keys.DRAW_SWITCH_SHADOWS] =
            !(it[Keys.DRAW_SWITCH_SHADOWS] ?: SettingsState.Default.drawSwitchShadows)
    }

    override suspend fun toggleDrawFabShadows() = edit {
        it[Keys.DRAW_FAB_SHADOWS] =
            !(it[Keys.DRAW_FAB_SHADOWS] ?: SettingsState.Default.drawFabShadows)
    }

    override suspend fun toggleDrawAppBarShadows() = edit {
        it[Keys.DRAW_APP_BAR_SHADOWS] =
            !(it[Keys.DRAW_APP_BAR_SHADOWS] ?: SettingsState.Default.drawAppBarShadows)
    }

    override suspend fun toggleIsCenterAlignDialogButtons() = edit {
        it[Keys.CENTER_ALIGN_DIALOG_BUTTONS] = !(it[Keys.CENTER_ALIGN_DIALOG_BUTTONS]
            ?: SettingsState.Default.isCenterAlignDialogButtons)
    }

    override suspend fun setMotionDurationScale(scale: Float) =
        edit { it[Keys.MOTION_DURATION_SCALE] = scale }

    override suspend fun setSystemBarsVisibility(systemBarsVisibility: SystemBarsVisibility) =
        edit { it[Keys.SYSTEM_BARS_VISIBILITY] = systemBarsVisibility.ordinal }

    override suspend fun toggleIsSystemBarsVisibleBySwipe() = edit {
        it[Keys.SYSTEM_BARS_VISIBLE_BY_SWIPE] = !(it[Keys.SYSTEM_BARS_VISIBLE_BY_SWIPE]
            ?: SettingsState.Default.isSystemBarsVisibleBySwipe)
    }

    override suspend fun toggleAllowCrashlytics() = edit {
        it[Keys.ALLOW_COLLECT_CRASHLYTICS] = !(it[Keys.ALLOW_COLLECT_CRASHLYTICS]
            ?: SettingsState.Default.allowCollectCrashlytics)
    }

    override suspend fun toggleAllowAnalytics() = edit {
        it[Keys.ALLOW_COLLECT_ANALYTICS] =
            !(it[Keys.ALLOW_COLLECT_ANALYTICS] ?: SettingsState.Default.allowCollectAnalytics)
    }

    override suspend fun toggleSecureMode() = edit {
        it[Keys.SECURE_MODE] = !(it[Keys.SECURE_MODE] ?: SettingsState.Default.isSecureMode)
    }

    override suspend fun setMainScreenTitle(title: String) =
        edit { it[Keys.MAIN_SCREEN_TITLE] = title }

    override suspend fun registerAppOpen() = edit {
        it[Keys.APP_OPEN_COUNT] = (it[Keys.APP_OPEN_COUNT] ?: 0) + 1
    }

    override suspend fun setDailyGoalXp(xp: Int) = edit { it[Keys.DAILY_GOAL_XP] = xp }

    override suspend fun toggleReminderEnabled() = edit {
        it[Keys.REMINDER_ENABLED] =
            !(it[Keys.REMINDER_ENABLED] ?: SettingsState.Default.reminderEnabled)
    }

    override suspend fun setReminderTime(hour: Int, minute: Int) = edit {
        it[Keys.REMINDER_HOUR] = hour
        it[Keys.REMINDER_MINUTE] = minute
    }

    override suspend fun toggleStreakAlertsEnabled() = edit {
        it[Keys.STREAK_ALERTS_ENABLED] =
            !(it[Keys.STREAK_ALERTS_ENABLED] ?: SettingsState.Default.streakAlertsEnabled)
    }

    override suspend fun setHasRequestedNotificationPermission() = edit {
        it[Keys.NOTIFICATION_PERMISSION_REQUESTED] = true
    }

    override suspend fun createBackupFile(): ByteArray = ByteArray(0)

    override suspend fun restoreFromBackupFile(
        backupFileUri: String,
        onSuccess: () -> Unit,
        onFailure: (Throwable) -> Unit,
    ) {
        onFailure(UnsupportedOperationException("Backup/restore not yet implemented"))
    }

    override suspend fun resetSettings() = edit { it.clear() }

    override fun createBackupFilename(): String = "hijean_backup_${System.currentTimeMillis()}.json"

    override fun isInstalledFromPlayStore(): Boolean = false
}
