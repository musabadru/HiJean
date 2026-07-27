
package com.musabadru.hijeans.core.domain.chores

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ChoreRepository {

    fun observeActiveChores(): Flow<List<Chore>>

    fun observeChoresDueBy(date: LocalDate): Flow<List<Chore>>

    suspend fun getChore(id: Long): Chore?

    suspend fun upsert(chore: Chore): Long

    suspend fun setNextDueOn(id: Long, date: LocalDate)

    suspend fun archive(id: Long)

    suspend fun delete(id: Long)
}
