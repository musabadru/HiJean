
package com.musabadru.hijeans.core.crash.presentation.screenLogic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import com.arkivanov.decompose.ComponentContext
import com.musabadru.hijeans.core.crash.presentation.components.CrashInfo
import com.musabadru.hijeans.core.domain.coroutines.DispatchersHolder
import com.musabadru.hijeans.core.domain.utils.runSuspendCatching
import com.musabadru.hijeans.core.settings.domain.SettingsManager
import com.musabadru.hijeans.core.settings.domain.model.SettingsState
import com.musabadru.hijeans.core.ui.utils.BaseComponent
import com.musabadru.hijeans.core.ui.utils.state.update
import com.musabadru.hijeans.core.utils.Logger
import com.musabadru.hijeans.core.utils.makeLog
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking

class CrashComponent @AssistedInject internal constructor(
    @Assisted componentContext: ComponentContext,
    @Assisted val crashInfo: CrashInfo,
    private val settingsManager: SettingsManager,
    dispatchersHolder: DispatchersHolder
) : BaseComponent(dispatchersHolder, componentContext) {

    private val _settingsState = mutableStateOf(SettingsState.Default)
    val settingsState: SettingsState by _settingsState

    private val _isSendingLogs = mutableStateOf(false)
    val isSendingLogs by _isSendingLogs

    init {
        runBlocking {
            _settingsState.value = settingsManager.getSettingsState()
        }
        settingsManager.settingsState.onEach {
            _settingsState.value = it
        }.launchIn(componentScope)

        crashInfo.makeLog("CrashComponent")
    }

    fun shareLogs() {
        componentScope.launch {
            _isSendingLogs.update { true }
            runSuspendCatching {
                Logger.shareLogs()
            }
            _isSendingLogs.update { false }
        }
    }

    @AssistedFactory
    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            crashInfo: CrashInfo
        ): CrashComponent
    }

}