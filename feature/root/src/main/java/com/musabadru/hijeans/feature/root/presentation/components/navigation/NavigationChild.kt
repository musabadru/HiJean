package com.musabadru.hijeans.feature.root.presentation.components.navigation

import androidx.compose.runtime.Composable
import com.musabadru.hijeans.feature.settings.presentation.SettingsContent
import com.musabadru.hijeans.feature.settings.presentation.screenLogic.SettingsComponent
import com.musabadru.hijeans.feature.today.presentation.TodayContent
import com.musabadru.hijeans.feature.today.presentation.screenLogic.TodayComponent

internal sealed interface NavigationChild {

    @Composable
    fun Content()

    class Main(private val component: TodayComponent) : NavigationChild {
        @Composable
        override fun Content() = TodayContent(component)
    }

    class Settings(private val component: SettingsComponent) : NavigationChild {
        @Composable
        override fun Content() = SettingsContent(component)
    }
}
