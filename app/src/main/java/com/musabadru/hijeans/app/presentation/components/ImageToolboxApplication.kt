
package com.musabadru.hijeans.app.presentation.components

import com.musabadru.hijeans.app.presentation.components.functions.attachLogWriter
import com.musabadru.hijeans.app.presentation.components.functions.setupFlags
import com.musabadru.hijeans.app.presentation.components.utils.isMain
import com.musabadru.hijeans.core.crash.presentation.components.applyGlobalExceptionHandler
import com.musabadru.hijeans.core.domain.coroutines.AppScope
import com.musabadru.hijeans.core.domain.remote.AnalyticsManager
import com.musabadru.hijeans.core.resources.emoji.Emoji.initEmoji
import com.musabadru.hijeans.core.ui.utils.ComposeApplication
import com.musabadru.hijeans.core.utils.initAppContext
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject


@HiltAndroidApp
class ImageToolboxApplication : ComposeApplication(), Configuration.Provider {

    @Inject
    lateinit var appScope: AppScope

    @Inject
    lateinit var analyticsManager: AnalyticsManager

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private var isSetupCompleted: Boolean = false

    override fun onCreate() {
        super.onCreate()
        runSetup()
    }

    override fun runSetup() {
        if (isSetupCompleted) return

        if (isMain()) {
            setupFlags()
            initAppContext()
            initEmoji()
            attachLogWriter()
            applyGlobalExceptionHandler()

            isSetupCompleted = true
        }
    }

}
