
package com.musabadru.hijeans.core.data.chores

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        ChoreEntity::class,
        AreaEntity::class,
        CompletionEntity::class,
        ProgressEntity::class,
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
internal abstract class HiJeanDatabase : RoomDatabase() {
    abstract fun choreDao(): ChoreDao
    abstract fun areaDao(): AreaDao
    abstract fun completionDao(): CompletionDao
    abstract fun progressDao(): ProgressDao
}
