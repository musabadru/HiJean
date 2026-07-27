package com.musabadru.hijeans.feature.root.presentation.components.navigation

import androidx.compose.runtime.Composable
import com.musabadru.hijeans.feature.chores.presentation.ChoresContent
import com.musabadru.hijeans.feature.chores.presentation.screenLogic.ChoresComponent
import com.musabadru.hijeans.feature.progress.presentation.ProgressContent
import com.musabadru.hijeans.feature.progress.presentation.screenLogic.ProgressComponent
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

    class Chores(private val component: ChoresComponent) : NavigationChild {
        @Composable
        override fun Content() = ChoresContent(component)
    }

    class Progress(private val component: ProgressComponent) : NavigationChild {
        @Composable
        override fun Content() = ProgressContent(component)
    }

    class Settings(private val component: SettingsComponent) : NavigationChild {
        @Composable
        override fun Content() = SettingsContent(component)
    }
}
