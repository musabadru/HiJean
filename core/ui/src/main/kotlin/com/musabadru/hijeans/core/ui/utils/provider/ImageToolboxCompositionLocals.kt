
package com.musabadru.hijeans.core.ui.utils.provider

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import com.musabadru.hijeans.core.settings.domain.model.SettingsState
import com.musabadru.hijeans.core.settings.presentation.provider.LocalIsNightMode
import com.musabadru.hijeans.core.settings.presentation.provider.LocalSettingsState
import com.musabadru.hijeans.core.settings.presentation.provider.resolveIsNightMode
import com.musabadru.hijeans.core.ui.theme.ImageToolboxThemeSurface
import com.musabadru.hijeans.core.ui.utils.confetti.ConfettiHost
import com.musabadru.hijeans.core.ui.utils.helper.rememberSafeUriHandler
import com.musabadru.hijeans.core.ui.utils.navigation.Screen
import com.musabadru.hijeans.core.ui.widget.enhanced.rememberEnhancedHapticFeedback
import com.musabadru.hijeans.core.ui.widget.other.ToastHost

@Composable
fun ImageToolboxCompositionLocals(
    settingsState: SettingsState,
    currentScreen: Screen? = null,
    onNavigate: (Screen) -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    val customHapticFeedback = rememberEnhancedHapticFeedback(settingsState.hapticsStrength)
    val screenSize = rememberScreenSize()
    val safeUriHandler = rememberSafeUriHandler()
    val isNightMode = resolveIsNightMode(settingsState.nightMode)

    val values = remember(
        settingsState,
        customHapticFeedback,
        screenSize,
        currentScreen,
        safeUriHandler,
        isNightMode
    ) {
        derivedStateOf {
            arrayOf(
                LocalSettingsState provides settingsState,
                LocalIsNightMode provides isNightMode,
                LocalHapticFeedback provides customHapticFeedback,
                LocalScreenSize provides screenSize,
                LocalCurrentScreen provides currentScreen,
                LocalUriHandler provides safeUriHandler
            )
        }
    }

    CompositionLocalProvider(
        *values.value,
        content = {
            ImageToolboxThemeSurface {
                content()

                ConfettiHost()

                ToastHost()
            }
        }
    )
}

val LocalCurrentScreen =
    compositionLocalOf<Screen?> { error("LocalCurrentScreen not present") }
