
package com.musabadru.hijeans.feature.settings.di

import com.musabadru.hijeans.core.settings.domain.SettingsManager
import com.musabadru.hijeans.feature.settings.data.DataStoreSettingsManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class SettingsBindsModule {

    @Binds
    @Singleton
    abstract fun settingsManager(impl: DataStoreSettingsManager): SettingsManager

}
