
package com.musabadru.hijeans.core.crash.di

import com.musabadru.hijeans.core.crash.data.AnalyticsManagerImpl
import com.musabadru.hijeans.core.domain.remote.AnalyticsManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object CrashModule {

    @Provides
    @Singleton
    fun analyticsManager(): AnalyticsManager = AnalyticsManagerImpl

}