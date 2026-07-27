
package com.musabadru.hijeans.feature.root.presentation.components

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.musabadru.hijeans.feature.root.presentation.screenLogic.RootComponent

@Composable
internal fun ScreenSelector(
    component: RootComponent
) {
    val childStack by component.childStack.subscribeAsState()

    Children(
        stack = childStack,
        modifier = Modifier.fillMaxSize(),
        content = { child ->
            child.instance.Content()
        }
    )
}
