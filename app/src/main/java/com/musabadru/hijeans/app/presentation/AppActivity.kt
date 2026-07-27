
package com.musabadru.hijeans.app.presentation

import android.content.Intent
import androidx.compose.runtime.Composable
import com.arkivanov.decompose.retainedComponent
import com.musabadru.hijeans.core.ui.utils.ComposeActivity
import com.musabadru.hijeans.feature.root.presentation.RootContent
import com.musabadru.hijeans.feature.root.presentation.screenLogic.RootComponent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AppActivity : ComposeActivity() {

    @Inject
    lateinit var rootComponentFactory: RootComponent.Factory

    private val component: RootComponent by lazy {
        retainedComponent(factory = rootComponentFactory::invoke)
    }

    @Composable
    override fun Content() = RootContent(component = component)

}