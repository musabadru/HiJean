
package com.musabadru.hijeans.core.ui.widget.color_picker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.musabadru.hijeans.core.domain.model.toColorModel
import com.musabadru.hijeans.core.resources.Icons
import com.musabadru.hijeans.core.resources.R
import com.musabadru.hijeans.core.resources.icons.Bookmark
import com.musabadru.hijeans.core.resources.icons.BookmarkRemove
import com.musabadru.hijeans.core.resources.icons.Palette
import com.musabadru.hijeans.core.resources.utils.animation.animateColorAsState
import com.musabadru.hijeans.core.settings.presentation.provider.LocalSettingsInteractor
import com.musabadru.hijeans.core.settings.presentation.provider.LocalSettingsState
import com.musabadru.hijeans.core.ui.utils.helper.toColor
import com.musabadru.hijeans.core.ui.widget.enhanced.EnhancedButton
import com.musabadru.hijeans.core.ui.widget.enhanced.EnhancedIconButton
import com.musabadru.hijeans.core.ui.widget.enhanced.EnhancedModalBottomSheet
import com.musabadru.hijeans.core.ui.widget.enhanced.enhancedVerticalScroll
import com.musabadru.hijeans.core.ui.widget.text.AutoSizeText
import com.musabadru.hijeans.core.ui.widget.text.TitleItem
import kotlinx.coroutines.launch

@Composable
fun ColorPickerSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    color: Color?,
    onColorSelected: (Color) -> Unit,
    allowAlpha: Boolean,
    additionalContent: @Composable ColumnScope.(onColorChange: (Color) -> Unit) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var tempColor by remember(visible) {
        mutableStateOf(color ?: Color.Black)
    }
    val settingsState = LocalSettingsState.current

    val simpleSettingsInteractor = LocalSettingsInteractor.current
    EnhancedModalBottomSheet(
        sheetContent = {
            Box {
                Column(
                    modifier = Modifier
                        .enhancedVerticalScroll(rememberScrollState(), reverseScrolling = true)
                        .padding(24.dp)
                ) {
                    BasicColorsCard(
                        value = tempColor,
                        onValueChange = { tempColor = it },
                        allowAlpha = allowAlpha,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    RecentAndFavoriteColorsCard(
                        onRecentColorClick = { tempColor = it },
                        onFavoriteColorClick = { tempColor = it }
                    )

                    additionalContent { tempColor = it }

                    ColorSelection(
                        value = tempColor,
                        onValueChange = { tempColor = it },
                        withAlpha = allowAlpha
                    )
                }
            }
        },
        visible = visible,
        onDismiss = {
            if (!it) onDismiss()
        },
        title = {
            TitleItem(
                text = stringResource(R.string.color),
                icon = Icons.Rounded.Palette
            )
        },
        confirmButton = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val favoriteColors = settingsState.favoriteColors.map { it.toColor() }

                val inFavorite by remember(tempColor, favoriteColors) {
                    derivedStateOf {
                        tempColor in favoriteColors
                    }
                }

                val containerColor by animateColorAsState(
                    if (inFavorite) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.surfaceContainer
                )
                val contentColor by animateColorAsState(
                    if (inFavorite) MaterialTheme.colorScheme.onTertiaryContainer
                    else MaterialTheme.colorScheme.onBackground
                )

                EnhancedIconButton(
                    containerColor = containerColor,
                    contentColor = contentColor,
                    onClick = {
                        scope.launch {
                            simpleSettingsInteractor.toggleFavoriteColor(
                                tempColor.toArgb().toColorModel()
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (inFavorite) {
                            Icons.Rounded.BookmarkRemove
                        } else {
                            Icons.Rounded.Bookmark
                        },
                        contentDescription = null
                    )
                }
                EnhancedButton(
                    onClick = {
                        scope.launch {
                            simpleSettingsInteractor.toggleRecentColor(
                                tempColor.toArgb().toColorModel()
                            )
                        }
                        onColorSelected(tempColor)
                        onDismiss()
                    }
                ) {
                    AutoSizeText(stringResource(R.string.ok))
                }
            }
        }
    )
}