@file:Suppress("PLUGIN_IS_NOT_ENABLED")

package com.musabadru.hijeans.core.ui.utils.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

@Serializable
@Stable
@Immutable
sealed class Screen(
    open val id: Int,
    @StringRes val title: Int = 0,
    @StringRes val subtitle: Int = 0
) {

    val simpleName: String by lazy { this::class.simpleName.orEmpty() }

    @kotlinx.serialization.Transient
    open val icon: ImageVector? = null

    @Serializable
    data class Settings(
        val searchQuery: String = ""
    ) : Screen(id = -3)

    @Serializable
    data object Main : Screen(id = -1)

    @Serializable
    data object Chores : Screen(id = -4)

    @Serializable
    data object Progress : Screen(id = -5)

    companion object {
        val entries: List<Screen> by lazy { listOf(Main, Chores, Progress, Settings()) }
    }
}
