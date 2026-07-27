
package com.musabadru.hijeans.feature.chores.presentation.screenLogic

import com.arkivanov.decompose.ComponentContext
import com.musabadru.hijeans.core.domain.chores.AreaRepository
import com.musabadru.hijeans.core.domain.chores.Chore
import com.musabadru.hijeans.core.domain.chores.ChoreArea
import com.musabadru.hijeans.core.domain.chores.ChoreRepository
import com.musabadru.hijeans.core.domain.chores.Difficulty
import com.musabadru.hijeans.core.domain.chores.Recurrence
import com.musabadru.hijeans.core.domain.chores.RecurrenceType
import com.musabadru.hijeans.core.domain.coroutines.DispatchersHolder
import com.musabadru.hijeans.core.ui.utils.BaseComponent
import com.musabadru.hijeans.core.ui.utils.navigation.Screen
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

data class AreaWithChores(
    val area: ChoreArea,
    val chores: List<Chore>,
)

class ChoresComponent @AssistedInject internal constructor(
    @Assisted componentContext: ComponentContext,
    @Assisted val onNavigate: (Screen) -> Unit,
    private val choreRepository: ChoreRepository,
    private val areaRepository: AreaRepository,
    dispatchersHolder: DispatchersHolder,
) : BaseComponent(dispatchersHolder, componentContext) {

    private val _groups = MutableStateFlow<List<AreaWithChores>>(emptyList())
    val groups: StateFlow<List<AreaWithChores>> = _groups.asStateFlow()

    private val _areas = MutableStateFlow<List<ChoreArea>>(emptyList())
    val areas: StateFlow<List<ChoreArea>> = _areas.asStateFlow()

    init {
        areaRepository.observeAreas()
            .onEach { _areas.value = it }
            .launchIn(componentScope)

        combineChores()
    }

    private fun combineChores() {
        combine(
            choreRepository.observeActiveChores(),
            areaRepository.observeAreas()
        ) { chores, areas ->
            areas.map { area ->
                AreaWithChores(area, chores.filter { it.areaId == area.id })
            }.filter { it.chores.isNotEmpty() }
        }.onEach { _groups.value = it }.launchIn(componentScope)
    }

    fun updateChore(
        chore: Chore,
        title: String,
        areaId: Long,
        difficulty: Difficulty,
        recurrenceType: RecurrenceType,
    ) {
        componentScope.launch {
            choreRepository.upsert(
                chore.copy(
                    title = title.trim(),
                    areaId = areaId,
                    difficulty = difficulty,
                    recurrence = Recurrence(type = recurrenceType),
                )
            )
        }
    }

    fun archiveChore(chore: Chore) {
        componentScope.launch {
            choreRepository.archive(chore.id)
        }
    }

    fun deleteChore(chore: Chore) {
        componentScope.launch {
            choreRepository.delete(chore.id)
        }
    }

    @AssistedFactory
    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            onNavigate: (Screen) -> Unit,
        ): ChoresComponent
    }
}
