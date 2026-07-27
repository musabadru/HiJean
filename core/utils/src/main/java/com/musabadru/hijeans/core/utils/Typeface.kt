
package com.musabadru.hijeans.core.utils

import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.musabadru.hijeans.core.settings.domain.model.FontType

fun FontType?.toTypeface(): Typeface? = when (this) {
    null -> null
    is FontType.File -> Typeface.createFromFile(this.path)
    is FontType.Resource -> ResourcesCompat.getFont(
        appContext,
        this.resId
    )
}