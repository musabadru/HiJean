
package com.musabadru.hijeans.core.data.coroutines

import com.musabadru.hijeans.core.di.DecodingDispatcher
import com.musabadru.hijeans.core.di.DefaultDispatcher
import com.musabadru.hijeans.core.di.EncodingDispatcher
import com.musabadru.hijeans.core.di.IoDispatcher
import com.musabadru.hijeans.core.di.UiDispatcher
import com.musabadru.hijeans.core.domain.coroutines.DispatchersHolder
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext

internal data class AndroidDispatchersHolder @Inject constructor(
    @UiDispatcher override val uiDispatcher: CoroutineContext,
    @IoDispatcher override val ioDispatcher: CoroutineContext,
    @EncodingDispatcher override val encodingDispatcher: CoroutineContext,
    @DecodingDispatcher override val decodingDispatcher: CoroutineContext,
    @DefaultDispatcher override val defaultDispatcher: CoroutineContext
) : DispatchersHolder