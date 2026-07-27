
package com.musabadru.hijeans.core.ui.widget.saver

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.musabadru.hijeans.core.domain.model.Pt
import com.musabadru.hijeans.core.domain.model.pt
import com.musabadru.hijeans.core.ui.theme.toColor

val ColorSaver: Saver<Color, Int> = Saver(
    save = {
        it.toArgb()
    },
    restore = {
        it.toColor()
    }
)

val DpSaver: Saver<Dp, Float> = Saver(
    save = {
        it.value
    },
    restore = {
        it.dp
    }
)

val PtSaver: Saver<Pt, Float> = Saver(
    save = {
        it.value
    },
    restore = {
        it.pt
    }
)

val OffsetSaver: Saver<Offset?, Any> = listSaver<Offset?, Float>(
    save = {
        listOfNotNull(it?.x, it?.y)
    },
    restore = {
        if (it.isEmpty()) null
        else Offset(it[0], it[1])
    }
)