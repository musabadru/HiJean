
package com.musabadru.hijeans.feature.root.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.musabadru.hijeans.core.ui.utils.provider.ImageToolboxCompositionLocals
import com.musabadru.hijeans.feature.root.presentation.components.ScreenSelector
import com.musabadru.hijeans.feature.root.presentation.screenLogic.RootComponent

@Composable
fun RootContent(
    component: RootComponent
) {
    val stack by component.childStack.subscribeAsState()

    ImageToolboxCompositionLocals(
        settingsState = component.settingsState,
        currentScreen = stack.items.lastOrNull()?.configuration,
        onNavigate = component::navigateTo
    ) {
        ScreenSelector(component)
    }
}
