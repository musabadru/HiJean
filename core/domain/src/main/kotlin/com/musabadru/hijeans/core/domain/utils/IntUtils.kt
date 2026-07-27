
package com.musabadru.hijeans.core.domain.utils

fun Int.toBoolean() = this != 0

fun Boolean.toInt() = if (this) 1 else 0