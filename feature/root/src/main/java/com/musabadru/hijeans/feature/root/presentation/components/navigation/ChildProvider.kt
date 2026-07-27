package com.musabadru.hijeans.feature.root.presentation.components.navigation

import com.arkivanov.decompose.ComponentContext
import com.musabadru.hijeans.core.ui.utils.navigation.Screen
import com.musabadru.hijeans.feature.chores.presentation.screenLogic.ChoresComponent
import com.musabadru.hijeans.feature.progress.presentation.screenLogic.ProgressComponent
import com.musabadru.hijeans.feature.root.presentation.components.navigation.NavigationChild.Chores
import com.musabadru.hijeans.feature.root.presentation.components.navigation.NavigationChild.Main
import com.musabadru.hijeans.feature.root.presentation.components.navigation.NavigationChild.Progress
import com.musabadru.hijeans.feature.root.presentation.components.navigation.NavigationChild.Settings
import com.musabadru.hijeans.feature.root.presentation.screenLogic.RootComponent
import com.musabadru.hijeans.feature.settings.presentation.screenLogic.SettingsComponent
import com.musabadru.hijeans.feature.today.presentation.screenLogic.TodayComponent
import javax.inject.Inject

internal class ChildProvider @Inject constructor(
    private val todayComponentFactory: TodayComponent.Factory,
    private val choresComponentFactory: ChoresComponent.Factory,
    private val progressComponentFactory: ProgressComponent.Factory,
    private val settingsComponentFactory: SettingsComponent.Factory,
) {
    fun RootComponent.createChild(
        config: Screen,
        componentContext: ComponentContext
    ): NavigationChild = when (config) {
        Screen.Main -> Main(
            todayComponentFactory(
                componentContext = componentContext,
                onNavigate = ::navigateToNew
            )
        )

        Screen.Chores -> Chores(
            choresComponentFactory(
                componentContext = componentContext,
                onNavigate = ::navigateToNew
            )
        )

        Screen.Progress -> Progress(
            progressComponentFactory(
                componentContext = componentContext,
                onNavigate = ::navigateToNew
            )
        )

        is Screen.Settings -> Settings(
            settingsComponentFactory(
                componentContext = componentContext,
                onGoBack = ::navigateBack,
                initialSearchQuery = config.searchQuery,
                onNavigate = ::navigateToNew
            )
        )
    }
}
