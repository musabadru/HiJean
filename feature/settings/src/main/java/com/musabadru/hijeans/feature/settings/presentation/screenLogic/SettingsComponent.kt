
package com.musabadru.hijeans.feature.settings.presentation.screenLogic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import com.arkivanov.decompose.ComponentContext
import com.musabadru.hijeans.core.domain.coroutines.DispatchersHolder
import com.musabadru.hijeans.core.settings.domain.SettingsManager
import com.musabadru.hijeans.core.settings.domain.model.NightMode
import com.musabadru.hijeans.core.settings.domain.model.SettingsState
import com.musabadru.hijeans.core.ui.utils.BaseComponent
import com.musabadru.hijeans.core.ui.utils.navigation.Screen
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking

class SettingsComponent @AssistedInject internal constructor(
    @Assisted componentContext: ComponentContext,
    @Assisted val onGoBack: (() -> Unit)?,
    @Assisted val initialSearchQuery: String,
    @Assisted val onNavigate: (Screen) -> Unit,
    private val settingsManager: SettingsManager,
    dispatchersHolder: DispatchersHolder,
) : BaseComponent(dispatchersHolder, componentContext) {

    private val _settingsState = mutableStateOf(SettingsState.Default)
    val settingsState: SettingsState by _settingsState

    init {
        runBlocking {
            _settingsState.value = settingsManager.getSettingsState()
        }
        settingsManager
            .settingsState
            .onEach { _settingsState.value = it }
            .launchIn(componentScope)
    }

    fun setNightMode(nightMode: NightMode) {
        componentScope.launch { settingsManager.setNightMode(nightMode) }
    }

    fun toggleDynamicColors() {
        componentScope.launch { settingsManager.toggleDynamicColors() }
    }

    fun toggleAmoledMode() {
        componentScope.launch { settingsManager.toggleAmoledMode() }
    }

    fun toggleConfettiEnabled() {
        componentScope.launch { settingsManager.toggleConfettiEnabled() }
    }

    fun setVibrationStrength(strength: Int) {
        componentScope.launch { settingsManager.setVibrationStrength(strength) }
    }

    fun setDailyGoalXp(xp: Int) {
        componentScope.launch { settingsManager.setDailyGoalXp(xp) }
    }

    fun toggleReminderEnabled() {
        componentScope.launch { settingsManager.toggleReminderEnabled() }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        componentScope.launch { settingsManager.setReminderTime(hour, minute) }
    }

    fun toggleStreakAlertsEnabled() {
        componentScope.launch { settingsManager.toggleStreakAlertsEnabled() }
    }

    @AssistedFactory
    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            onGoBack: (() -> Unit)?,
            initialSearchQuery: String,
            onNavigate: (Screen) -> Unit,
        ): SettingsComponent
    }

}
