
package com.musabadru.hijeans.feature.root.presentation.screenLogic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.items
import com.arkivanov.decompose.router.stack.navigate
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.value.Value
import com.musabadru.hijeans.core.data.reminders.ReminderScheduler
import com.musabadru.hijeans.core.domain.coroutines.DispatchersHolder
import com.musabadru.hijeans.core.settings.domain.SettingsManager
import com.musabadru.hijeans.core.settings.domain.model.SettingsState
import com.musabadru.hijeans.core.ui.utils.BaseComponent
import com.musabadru.hijeans.core.ui.utils.navigation.Screen
import com.musabadru.hijeans.feature.root.presentation.components.navigation.ChildProvider
import com.musabadru.hijeans.feature.root.presentation.components.navigation.NavigationChild
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking

class RootComponent @AssistedInject internal constructor(
    @Assisted componentContext: ComponentContext,
    private val settingsManager: SettingsManager,
    private val childProvider: ChildProvider,
    private val reminderScheduler: ReminderScheduler,
    dispatchersHolder: DispatchersHolder,
) : BaseComponent(dispatchersHolder, componentContext) {

    private val _settingsState = mutableStateOf(SettingsState.Default)
    val settingsState: SettingsState by _settingsState

    private val navController = StackNavigation<Screen>()

    internal val childStack: Value<ChildStack<Screen, NavigationChild>> by lazy {
        childStack(
            source = navController,
            initialConfiguration = Screen.Main,
            serializer = Screen.serializer(),
            handleBackButton = true,
            childFactory = { screen, context ->
                with(childProvider) {
                    createChild(
                        config = screen,
                        componentContext = context
                    )
                }
            }
        )
    }

    init {
        runBlocking {
            _settingsState.value = settingsManager.getSettingsState()
        }
        settingsManager
            .settingsState
            .onEach { state ->
                _settingsState.value = state
                reminderScheduler.reschedule(state.reminderEnabled, state.reminderHour, state.reminderMinute)
            }
            .launchIn(componentScope)

        componentScope.launch {
            settingsManager.registerAppOpen()
        }
    }

    fun navigateTo(screen: Screen) {
        navController.pushNew(screen)
    }

    /** Tab-style navigation: replaces the whole stack so switching tabs never grows it. */
    fun navigateToNew(screen: Screen) {
        if (childStack.items.lastOrNull()?.configuration == screen) return
        navController.navigate { listOf(screen) }
    }

    fun navigateBack() {
        navController.pop()
    }

    @AssistedFactory
    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext
        ): RootComponent
    }

}
