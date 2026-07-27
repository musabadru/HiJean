
package com.musabadru.hijeans.core.ui.widget.controls

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.musabadru.hijeans.core.resources.Icons
import com.musabadru.hijeans.core.resources.icons.Redo
import com.musabadru.hijeans.core.resources.icons.Undo
import com.musabadru.hijeans.core.ui.widget.enhanced.EnhancedIconButton
import com.musabadru.hijeans.core.ui.widget.modifier.ShapeDefaults
import com.musabadru.hijeans.core.ui.widget.modifier.container

@Composable
fun UndoRedoButtons(
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    resultPadding: Dp = 0.dp
) {
    Row(
        modifier = modifier.container(
            shape = ShapeDefaults.circle,
            color = color,
            resultPadding = resultPadding
        )
    ) {
        EnhancedIconButton(
            enabled = canUndo,
            onClick = onUndo
        ) {
            Icon(
                imageVector = Icons.Rounded.Undo,
                contentDescription = "Undo"
            )
        }
        EnhancedIconButton(
            enabled = canRedo,
            onClick = onRedo
        ) {
            Icon(
                imageVector = Icons.Rounded.Redo,
                contentDescription = "Redo"
            )
        }
    }
}