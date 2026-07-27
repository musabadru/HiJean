
package com.musabadru.hijeans.core.ui.widget.palette_selection

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.t8rin.dynamic.theme.PaletteStyle
import com.musabadru.hijeans.core.resources.Icons
import com.musabadru.hijeans.core.resources.icons.RadioButtonChecked
import com.musabadru.hijeans.core.resources.icons.RadioButtonUnchecked
import com.musabadru.hijeans.core.resources.utils.animation.animateColorAsState
import com.musabadru.hijeans.core.settings.presentation.provider.LocalSettingsState
import com.musabadru.hijeans.core.ui.theme.takeColorFromScheme
import com.musabadru.hijeans.core.ui.utils.provider.SafeLocalContainerColor
import com.musabadru.hijeans.core.ui.widget.modifier.ShapeDefaults
import com.musabadru.hijeans.core.ui.widget.preferences.PreferenceItem
import com.musabadru.hijeans.core.utils.appContext

@Composable
fun PaletteStyleSelectionItem(
    style: PaletteStyle,
    onClick: () -> Unit
) {
    val settingsState = LocalSettingsState.current
    val selected = PaletteStyle.entries.getOrNull(settingsState.themeStyle) == style

    PreferenceItem(
        onClick = onClick,
        title = style.getTitle(appContext),
        subtitle = style.getSubtitle(appContext),
        containerColor = takeColorFromScheme {
            if (selected) secondaryContainer
            else SafeLocalContainerColor
        },
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = settingsState.borderWidth,
                color = animateColorAsState(
                    if (selected) MaterialTheme.colorScheme
                        .onSecondaryContainer
                        .copy(alpha = 0.5f)
                    else Color.Transparent
                ).value,
                shape = ShapeDefaults.default
            ),
        endIcon = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked
    )
}