
package com.musabadru.hijeans.core.data.chores

import com.musabadru.hijeans.core.domain.chores.Progress
import com.musabadru.hijeans.core.domain.chores.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class ProgressRepositoryImpl @Inject constructor(
    private val dao: ProgressDao,
) : ProgressRepository {

    override fun observeProgress(): Flow<Progress> =
        dao.observe().map { it?.toDomain() ?: Progress() }

    override suspend fun getProgress(): Progress = dao.get()?.toDomain() ?: Progress()

    override suspend fun updateProgress(progress: Progress) = dao.upsert(progress.toEntity())
}
