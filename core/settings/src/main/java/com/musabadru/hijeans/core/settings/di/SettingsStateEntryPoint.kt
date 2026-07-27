
package com.musabadru.hijeans.core.settings.di

import com.musabadru.hijeans.core.settings.domain.SettingsManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SettingsStateEntryPoint {
    val settingsManager: SettingsManager
}