
package com.musabadru.hijeans.core.ui.utils

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.createLifecycleAwareWindowRecomposer
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.color.DynamicColors
import com.google.android.material.color.DynamicColorsOptions
import com.musabadru.hijeans.core.di.entryPoint
import com.musabadru.hijeans.core.domain.coroutines.DispatchersHolder
import com.musabadru.hijeans.core.domain.model.SystemBarsVisibility
import com.musabadru.hijeans.core.domain.remote.AnalyticsManager
import com.musabadru.hijeans.core.domain.resource.ResourceManager
import com.musabadru.hijeans.core.domain.utils.smartJob
import com.musabadru.hijeans.core.settings.di.SettingsStateEntryPoint
import com.musabadru.hijeans.core.settings.domain.SettingsManager
import com.musabadru.hijeans.core.settings.domain.model.SettingsState
import com.musabadru.hijeans.core.settings.presentation.provider.LocalSettingsInteractor
import com.musabadru.hijeans.core.settings.presentation.provider.asColorTuple
import com.musabadru.hijeans.core.ui.utils.ComposeApplication.Companion.wrap
import com.musabadru.hijeans.core.ui.utils.helper.ContextUtils.adjustFontSize
import com.musabadru.hijeans.core.ui.utils.helper.ReviewHandler
import com.musabadru.hijeans.core.ui.utils.provider.LocalResourceManager
import com.musabadru.hijeans.core.ui.utils.provider.LocalWindowSizeClass
import com.musabadru.hijeans.core.ui.utils.state.update
import com.musabadru.hijeans.core.utils.makeLog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
abstract class ComposeActivity : AppCompatActivity() {

    @Inject
    lateinit var analyticsManager: AnalyticsManager

    @Inject
    lateinit var dispatchersHolder: DispatchersHolder

    @Inject
    lateinit var resourceManager: ResourceManager

    private lateinit var settingsManager: SettingsManager

    private val activityScope: CoroutineScope
        get() = lifecycleScope + dispatchersHolder.defaultDispatcher

    private val windowInsetsController: WindowInsetsControllerCompat?
        get() = window?.let {
            WindowCompat.getInsetsController(it, it.decorView)
        }

    private val _settingsState = mutableStateOf(SettingsState.Default)
    private val settingsState: SettingsState by _settingsState

    @Composable
    abstract fun Content()

    open fun onFirstLaunch() = handleIntent(intent)

    open fun handleIntent(intent: Intent) = Unit

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    override fun attachBaseContext(newBase: Context) {
        newBase.entryPoint<SettingsStateEntryPoint> {
            this@ComposeActivity.settingsManager = this.settingsManager
            _settingsState.update {
                runBlocking {
                    settingsManager.getSettingsState()
                }
            }
            handleSystemBarsBehavior()
            handleSecureMode()
        }
        val newOverride = Configuration(newBase.resources?.configuration)
        settingsState.fontScale?.let { newOverride.fontScale = it }
        applyOverrideConfiguration(newOverride)
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        wrap(application)?.runSetup()

        observeReview()

        settingsManager
            .settingsState
            .onEach { state ->
                _settingsState.update { state }
                handleSystemBarsBehavior()
                handleSecureMode()
                updateFirebaseParams()
                applyDynamicColors()
            }
            .launchIn(activityScope)

        adjustFontSize(settingsState.fontScale)

        updateFirebaseParams()

        handleSystemBarsBehavior()

        handleSecureMode()

        if (savedInstanceState == null) onFirstLaunch()

        setContent(
            parent = window.decorView.createLifecycleAwareWindowRecomposer(
                coroutineContext = object : MotionDurationScale {
                    override val scaleFactor: Float get() = settingsState.motionDurationScale
                },
                lifecycle = lifecycle
            )
        ) {
            CompositionLocalProvider(
                LocalSettingsInteractor provides settingsManager,
                LocalResourceManager provides resourceManager,
                LocalWindowSizeClass provides calculateWindowSizeClass(this),
                content = ::Content
            )
        }
    }

    fun applyDynamicColors() {
        val colorTuple = settingsState.appColorTuple.asColorTuple()
        runCatching {
            DynamicColors.applyToActivityIfAvailable(
                this@ComposeActivity,
                DynamicColorsOptions.Builder()
                    .setContentBasedSource(colorTuple.primary.toArgb())
                    .build()
            )
        }.onFailure {
            it.makeLog("applyDynamicColors")
        }
    }

    private fun updateFirebaseParams() = analyticsManager.apply {
        updateAllowCollectCrashlytics(settingsState.allowCollectCrashlytics)
        updateAnalyticsCollectionEnabled(settingsState.allowCollectCrashlytics)
    }

    private var recreationJob: Job? by smartJob()

    override fun recreate() {
        recreationJob = activityScope.launch {
            delay(200L)
            runOnUiThread { super.recreate() }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) handleSystemBarsBehavior()
        handleSecureMode()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        handleSecureMode()
    }

    private fun handleSystemBarsBehavior() = runOnUiThread {
        windowInsetsController?.apply {
            when (settingsState.systemBarsVisibility) {
                SystemBarsVisibility.Auto -> {
                    val orientation = resources.configuration.orientation

                    show(STATUS_BARS)

                    if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
                        hide(NAV_BARS)
                    } else {
                        show(NAV_BARS)
                    }
                }

                SystemBarsVisibility.HideAll -> {
                    hide(SYSTEM_BARS)
                }

                SystemBarsVisibility.ShowAll -> {
                    show(SYSTEM_BARS)
                }

                SystemBarsVisibility.HideNavigationBar -> {
                    show(STATUS_BARS)
                    hide(NAV_BARS)
                }

                SystemBarsVisibility.HideStatusBar -> {
                    show(NAV_BARS)
                    hide(STATUS_BARS)
                }
            }

            systemBarsBehavior = if (settingsState.isSystemBarsVisibleBySwipe) {
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
        }
    }

    private fun handleSecureMode() = runOnUiThread {
        if (settingsState.isSecureMode) {
            window?.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            window?.clearFlags(
                WindowManager.LayoutParams.FLAG_SECURE
            )
        }
    }

    private fun observeReview() {
        lifecycleScope.launch {
            ReviewHandler.current.apply {
                reviewRequests.collect {
                    makeLog("collect reviewRequests")
                    showReview(this@ComposeActivity)
                }
            }
        }
    }

    companion object {
        private val NAV_BARS = WindowInsetsCompat.Type.navigationBars()
        private val SYSTEM_BARS = WindowInsetsCompat.Type.systemBars()
        private val STATUS_BARS = WindowInsetsCompat.Type.statusBars()
    }
}