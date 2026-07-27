
package com.musabadru.hijeans.app.presentation.components.functions

import com.musabadru.hijeans.app.presentation.components.ImageToolboxApplication
import com.musabadru.hijeans.core.resources.R
import com.musabadru.hijeans.core.ui.utils.helper.DeviceInfo
import com.musabadru.hijeans.core.utils.Logger
import com.musabadru.hijeans.core.utils.attachLogWriter


internal fun ImageToolboxApplication.attachLogWriter() {
    Logger.attachLogWriter(
        context = this@attachLogWriter,
        fileProvider = getString(R.string.file_provider),
        logsFilename = "image_toolbox_logs.txt",
        startupLog = Logger.Log(
            tag = "Device Info",
            message = "--${DeviceInfo.get()}--",
            level = Logger.Level.Info
        ),
        errorHandler = analyticsManager::sendReport,
        isSyncCreate = false
    )
}