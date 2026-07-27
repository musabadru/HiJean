
package com.musabadru.hijeans.core.data.di

import com.musabadru.hijeans.core.data.coroutines.AndroidDispatchersHolder
import com.musabadru.hijeans.core.data.coroutines.AppScopeImpl
import com.musabadru.hijeans.core.data.utils.executorDispatcher
import com.musabadru.hijeans.core.di.DecodingDispatcher
import com.musabadru.hijeans.core.di.DefaultDispatcher
import com.musabadru.hijeans.core.di.EncodingDispatcher
import com.musabadru.hijeans.core.di.IoDispatcher
import com.musabadru.hijeans.core.di.UiDispatcher
import com.musabadru.hijeans.core.domain.coroutines.AppScope
import com.musabadru.hijeans.core.domain.coroutines.DispatchersHolder
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import java.util.concurrent.Executors
import javax.inject.Singleton
import kotlin.coroutines.CoroutineContext


@Module
@InstallIn(SingletonComponent::class)
internal interface CoroutinesModule {

    @Binds
    @Singleton
    fun dispatchersHolder(
        dispatchers: AndroidDispatchersHolder
    ): DispatchersHolder

    @Binds
    @Singleton
    fun appScope(
        impl: AppScopeImpl
    ): AppScope

    companion object {

        @DefaultDispatcher
        @Singleton
        @Provides
        fun defaultDispatcher(): CoroutineContext = executorDispatcher {
            Executors.newCachedThreadPool()
        }

        @DecodingDispatcher
        @Singleton
        @Provides
        fun decodingDispatcher(): CoroutineContext = executorDispatcher {
            Executors.newFixedThreadPool(
                2 * Runtime.getRuntime().availableProcessors() + 1
            )
        }

        @EncodingDispatcher
        @Singleton
        @Provides
        fun encodingDispatcher(): CoroutineContext = executorDispatcher {
            Executors.newSingleThreadExecutor()
        }

        @IoDispatcher
        @Singleton
        @Provides
        fun ioDispatcher(): CoroutineContext = Dispatchers.IO

        @UiDispatcher
        @Singleton
        @Provides
        fun uiDispatcher(): CoroutineContext = Dispatchers.Main.immediate

    }

}