
package com.musabadru.hijeans.core.ui.utils.provider

import androidx.compose.runtime.compositionLocalOf
import com.musabadru.hijeans.core.domain.resource.ResourceManager

val LocalResourceManager = compositionLocalOf<ResourceManager> { error("ResourceManager") }