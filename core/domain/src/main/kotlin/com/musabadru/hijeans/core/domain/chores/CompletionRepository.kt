
package com.musabadru.hijeans.core.domain.chores

import kotlinx.coroutines.flow.Flow
import java.time.Instant

interface CompletionRepository {

    fun observeCompletionsBetween(start: Instant, end: Instant): Flow<List<Completion>>

    suspend fun recordCompletion(completion: Completion): Long

    suspend fun undoCompletion(id: Long)
}
