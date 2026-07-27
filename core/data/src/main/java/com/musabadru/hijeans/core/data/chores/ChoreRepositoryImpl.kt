
package com.musabadru.hijeans.core.data.chores

import com.musabadru.hijeans.core.domain.chores.Chore
import com.musabadru.hijeans.core.domain.chores.ChoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

internal class ChoreRepositoryImpl @Inject constructor(
    private val dao: ChoreDao,
) : ChoreRepository {

    override fun observeActiveChores(): Flow<List<Chore>> =
        dao.observeActive().map { list -> list.map { it.toDomain() } }

    override fun observeChoresDueBy(date: LocalDate): Flow<List<Chore>> =
        dao.observeDueBy(date).map { list -> list.map { it.toDomain() } }

    override suspend fun getChore(id: Long): Chore? = dao.getById(id)?.toDomain()

    override suspend fun upsert(chore: Chore): Long = dao.upsert(chore.toEntity())

    override suspend fun setNextDueOn(id: Long, date: LocalDate) = dao.setNextDueOn(id, date)

    override suspend fun archive(id: Long) = dao.archive(id)

    override suspend fun delete(id: Long) = dao.delete(id)
}
