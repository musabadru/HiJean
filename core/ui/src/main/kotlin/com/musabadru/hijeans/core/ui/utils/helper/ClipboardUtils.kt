
package com.musabadru.hijeans.core.ui.utils.helper

import android.content.ClipData
import android.content.Context
import android.net.Uri
import androidx.compose.ui.platform.ClipEntry

fun CharSequence.toClipData(
    label: String = "plain text"
): ClipData = ClipData.newPlainText(label, this)

fun Uri.asClip(
    context: Context,
    label: String = "Image"
): ClipEntry = ClipEntry(
    ClipData.newUri(
        context.contentResolver,
        label,
        this
    )
)
