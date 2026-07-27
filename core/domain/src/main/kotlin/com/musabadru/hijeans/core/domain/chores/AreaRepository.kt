
package com.musabadru.hijeans.core.domain.chores

import kotlinx.coroutines.flow.Flow

interface AreaRepository {

    fun observeAreas(): Flow<List<ChoreArea>>

    suspend fun upsert(area: ChoreArea): Long

    suspend fun seedDefaultsIfEmpty()
}
