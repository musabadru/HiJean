
package com.musabadru.hijeans.core.data.chores

import android.content.Context
import androidx.room.Room
import com.musabadru.hijeans.core.domain.chores.AreaRepository
import com.musabadru.hijeans.core.domain.chores.ChoreRepository
import com.musabadru.hijeans.core.domain.chores.CompletionRepository
import com.musabadru.hijeans.core.domain.chores.ProgressRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object ChoresDatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): HiJeanDatabase = Room.databaseBuilder(
        context,
        HiJeanDatabase::class.java,
        "hijean.db"
    ).build()

    @Provides
    fun provideChoreDao(db: HiJeanDatabase): ChoreDao = db.choreDao()

    @Provides
    fun provideAreaDao(db: HiJeanDatabase): AreaDao = db.areaDao()

    @Provides
    fun provideCompletionDao(db: HiJeanDatabase): CompletionDao = db.completionDao()

    @Provides
    fun provideProgressDao(db: HiJeanDatabase): ProgressDao = db.progressDao()

}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ChoresBindsModule {

    @Binds
    abstract fun bindChoreRepository(impl: ChoreRepositoryImpl): ChoreRepository

    @Binds
    abstract fun bindAreaRepository(impl: AreaRepositoryImpl): AreaRepository

    @Binds
    abstract fun bindCompletionRepository(impl: CompletionRepositoryImpl): CompletionRepository

    @Binds
    abstract fun bindProgressRepository(impl: ProgressRepositoryImpl): ProgressRepository
}
