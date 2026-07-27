
package com.musabadru.hijeans.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.musabadru.hijeans.core.settings.domain.model.SettingsState
import com.musabadru.hijeans.core.settings.presentation.provider.LocalIsNightMode
import com.musabadru.hijeans.core.settings.presentation.provider.LocalSettingsState

@Composable
fun ImageToolboxThemeForPreview(
    isDarkTheme: Boolean = false,
    keyColor: Color? = null,
    mapSettings: (SettingsState) -> SettingsState = { it },
    content: @Composable () -> Unit
) {
    val settingsState = mapSettings(
        SettingsState.Default.copy(
            appColorTuple = keyColor?.toArgb()?.toString() ?: SettingsState.Default.appColorTuple
        )
    )
    CompositionLocalProvider(
        LocalSettingsState provides settingsState,
        LocalIsNightMode provides isDarkTheme
    ) {
        ImageToolboxTheme(content = content)
    }
}
