
package com.musabadru.hijeans.core.data.chores

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

@Dao
interface ChoreDao {

    @Query("SELECT * FROM chores WHERE isArchived = 0 ORDER BY sortIndex, nextDueOn")
    fun observeActive(): Flow<List<ChoreEntity>>

    @Query("SELECT * FROM chores WHERE isArchived = 0 AND nextDueOn <= :date ORDER BY nextDueOn")
    fun observeDueBy(date: LocalDate): Flow<List<ChoreEntity>>

    @Query("SELECT * FROM chores WHERE id = :id")
    suspend fun getById(id: Long): ChoreEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(chore: ChoreEntity): Long

    @Query("UPDATE chores SET nextDueOn = :date WHERE id = :id")
    suspend fun setNextDueOn(id: Long, date: LocalDate)

    @Query("UPDATE chores SET isArchived = 1 WHERE id = :id")
    suspend fun archive(id: Long)

    @Query("DELETE FROM chores WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface AreaDao {

    @Query("SELECT * FROM areas ORDER BY id")
    fun observeAll(): Flow<List<AreaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(area: AreaEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(areas: List<AreaEntity>)

    @Query("SELECT COUNT(*) FROM areas")
    suspend fun count(): Int
}

@Dao
interface CompletionDao {

    @Query("SELECT * FROM completions WHERE completedAt >= :start AND completedAt < :end ORDER BY completedAt")
    fun observeBetween(start: Instant, end: Instant): Flow<List<CompletionEntity>>

    @Insert
    suspend fun insert(completion: CompletionEntity): Long

    @Query("DELETE FROM completions WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface ProgressDao {

    @Query("SELECT * FROM progress WHERE id = ${ProgressEntity.SINGLE_ROW_ID}")
    fun observe(): Flow<ProgressEntity?>

    @Query("SELECT * FROM progress WHERE id = ${ProgressEntity.SINGLE_ROW_ID}")
    suspend fun get(): ProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: ProgressEntity)
}
