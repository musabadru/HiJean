
package com.musabadru.hijeans.core.domain.chores

import kotlinx.coroutines.flow.Flow

interface ProgressRepository {

    fun observeProgress(): Flow<Progress>

    suspend fun getProgress(): Progress

    suspend fun updateProgress(progress: Progress)
}
