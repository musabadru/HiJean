
package com.musabadru.hijeans.core.settings.presentation.provider

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import com.t8rin.dynamic.theme.ColorTuple
import com.t8rin.dynamic.theme.PaletteStyle
import com.t8rin.dynamic.theme.rememberAppColorTuple
import com.musabadru.hijeans.core.resources.BuildConfig
import com.musabadru.hijeans.core.settings.domain.SettingsInteractor
import com.musabadru.hijeans.core.settings.domain.model.NightMode
import com.musabadru.hijeans.core.settings.domain.model.SettingsState
import com.musabadru.hijeans.core.settings.presentation.model.IconShape

val LocalSettingsState =
    compositionLocalOf<SettingsState> { error("SettingsState not present") }

val LocalSettingsInteractor =
    compositionLocalOf<SettingsInteractor> { error("SettingsInteractor not present") }

val LocalIsNightMode =
    compositionLocalOf<Boolean> { error("LocalIsNightMode not present") }

val SettingsState.paletteStyle: PaletteStyle
    get() = PaletteStyle.entries.getOrNull(themeStyle) ?: PaletteStyle.TonalSpot

fun SettingsState.resolvedIconShape(): IconShape? =
    IconShape.entries.getOrNull(iconShape ?: -1)

val defaultColorTuple = ColorTuple(
    if (BuildConfig.DEBUG) androidx.compose.ui.graphics.Color(0xFF3ADBD6)
    else androidx.compose.ui.graphics.Color(0xFF8FDB3A)
)

fun String.asColorTuple(): ColorTuple {
    val parts = split("*")
    fun Int.toComposeColor() = androidx.compose.ui.graphics.Color(this)
    return ColorTuple(
        primary = parts.getOrNull(0)?.toIntOrNull()?.toComposeColor()
            ?: defaultColorTuple.primary,
        secondary = parts.getOrNull(1)?.toIntOrNull()?.toComposeColor(),
        tertiary = parts.getOrNull(2)?.toIntOrNull()?.toComposeColor(),
        surface = parts.getOrNull(3)?.toIntOrNull()?.toComposeColor(),
        neutralVariant = parts.getOrNull(4)?.toIntOrNull()?.toComposeColor(),
        error = parts.getOrNull(5)?.toIntOrNull()?.toComposeColor(),
    )
}

fun String?.toColorTupleList(): List<ColorTuple> {
    val list = mutableListOf<ColorTuple>()
    this?.split("*")?.forEach { colorTuple ->
        list.add(colorTuple.asColorTuple())
    }
    if (list.isEmpty()) list.add(defaultColorTuple)
    return list.toHashSet().toList()
}

@Composable
fun rememberAppColorTuple(
    settingsState: SettingsState = LocalSettingsState.current
): ColorTuple = rememberAppColorTuple(
    defaultColorTuple = settingsState.appColorTuple.takeIf { it.isNotEmpty() }
        ?.asColorTuple()
        ?: defaultColorTuple,
    dynamicColor = settingsState.isDynamicColors,
    darkTheme = settingsState.nightMode == NightMode.Dark ||
        (settingsState.nightMode == NightMode.System && isSystemInDarkThemeFallback())
)

@Composable
private fun isSystemInDarkThemeFallback(): Boolean =
    androidx.compose.foundation.isSystemInDarkTheme()

@Composable
fun resolveIsNightMode(nightMode: NightMode): Boolean = when (nightMode) {
    NightMode.Dark -> true
    NightMode.Light -> false
    NightMode.System -> isSystemInDarkThemeFallback()
}

@Composable
@ReadOnlyComposable
fun SettingsState.isNightMode(): Boolean = LocalIsNightMode.current
