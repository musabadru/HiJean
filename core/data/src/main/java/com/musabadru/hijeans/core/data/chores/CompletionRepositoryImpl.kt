
package com.musabadru.hijeans.core.data.chores

import com.musabadru.hijeans.core.domain.chores.Completion
import com.musabadru.hijeans.core.domain.chores.CompletionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject

internal class CompletionRepositoryImpl @Inject constructor(
    private val dao: CompletionDao,
) : CompletionRepository {

    override fun observeCompletionsBetween(start: Instant, end: Instant): Flow<List<Completion>> =
        dao.observeBetween(start, end).map { list -> list.map { it.toDomain() } }

    override suspend fun recordCompletion(completion: Completion): Long = dao.insert(completion.toEntity())

    override suspend fun undoCompletion(id: Long) = dao.delete(id)
}
