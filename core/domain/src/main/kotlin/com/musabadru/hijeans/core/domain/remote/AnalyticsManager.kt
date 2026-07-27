
package com.musabadru.hijeans.core.domain.remote

interface AnalyticsManager {

    var allowCollectCrashlytics: Boolean

    var allowCollectAnalytics: Boolean

    fun updateAnalyticsCollectionEnabled(value: Boolean)

    fun updateAllowCollectCrashlytics(value: Boolean)

    fun sendReport(throwable: Throwable)

    fun registerScreenOpen(screenName: String)

    fun pushMetric(tag: String, metric: String)

}
