
package com.musabadru.hijeans.core.ui.utils.helper

import androidx.compose.ui.geometry.Rect
import com.musabadru.hijeans.core.domain.model.RectModel

fun Rect.toModel() = RectModel(
    left = left,
    top = top,
    right = right,
    bottom = bottom
)