
package com.musabadru.hijeans.feature.progress.presentation.screenLogic

import com.arkivanov.decompose.ComponentContext
import com.musabadru.hijeans.core.domain.chores.AreaRepository
import com.musabadru.hijeans.core.domain.chores.ChoreRepository
import com.musabadru.hijeans.core.domain.chores.CompletionRepository
import com.musabadru.hijeans.core.domain.chores.LevelCurve
import com.musabadru.hijeans.core.domain.chores.Progress
import com.musabadru.hijeans.core.domain.chores.ProgressRepository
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
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

data class DayXp(
    val date: LocalDate,
    val label: String,
    val xp: Int,
)

data class AreaCount(
    val areaName: String,
    val count: Int,
)

class ProgressComponent @AssistedInject internal constructor(
    @Assisted componentContext: ComponentContext,
    @Assisted val onNavigate: (Screen) -> Unit,
    private val progressRepository: ProgressRepository,
    private val completionRepository: CompletionRepository,
    choreRepository: ChoreRepository,
    areaRepository: AreaRepository,
    dispatchersHolder: DispatchersHolder,
) : BaseComponent(dispatchersHolder, componentContext) {

    private val zone = ZoneId.systemDefault()

    private val _progress = MutableStateFlow(Progress())
    val progress: StateFlow<Progress> = _progress.asStateFlow()

    private val _lastWeek = MutableStateFlow<List<DayXp>>(emptyList())
    val lastWeek: StateFlow<List<DayXp>> = _lastWeek.asStateFlow()

    private val _totalCompleted = MutableStateFlow(0)
    val totalCompleted: StateFlow<Int> = _totalCompleted.asStateFlow()

    private val _byArea = MutableStateFlow<List<AreaCount>>(emptyList())
    val byArea: StateFlow<List<AreaCount>> = _byArea.asStateFlow()

    val level: Int get() = LevelCurve.levelFor(progress.value.totalXp)
    val xpIntoLevel: Int get() = LevelCurve.xpIntoCurrentLevel(progress.value.totalXp)
    val xpToNextLevel: Int get() = LevelCurve.xpToNextLevel(progress.value.totalXp)

    init {
        progressRepository.observeProgress()
            .onEach { _progress.value = it }
            .launchIn(componentScope)

        val today = LocalDate.now(zone)
        val weekStart = today.minusDays(6)
        val startInstant = weekStart.atStartOfDay(zone).toInstant()
        val endInstant = today.plusDays(1).atStartOfDay(zone).toInstant()

        completionRepository.observeCompletionsBetween(startInstant, endInstant)
            .onEach { completions ->
                _totalCompleted.value = completions.size

                val byDay = completions.groupBy {
                    it.completedAt.atZone(zone).toLocalDate()
                }
                _lastWeek.value = (0..6).map { offset ->
                    val date = weekStart.plusDays(offset.toLong())
                    DayXp(
                        date = date,
                        label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                        xp = byDay[date]?.sumOf { c -> c.xpAwarded } ?: 0
                    )
                }
            }
            .launchIn(componentScope)

        combine(
            completionRepository.observeCompletionsBetween(
                LocalDate.of(2000, 1, 1).atStartOfDay(zone).toInstant(),
                today.plusDays(1).atStartOfDay(zone).toInstant()
            ),
            choreRepository.observeActiveChores(),
            areaRepository.observeAreas()
        ) { completions, chores, areas ->
            val choreToArea = chores.associate { it.id to it.areaId }
            val areaNames = areas.associate { it.id to it.name }
            completions
                .groupingBy { areaNames[choreToArea[it.choreId]] ?: "Other" }
                .eachCount()
                .map { (name, count) -> AreaCount(name, count) }
                .sortedByDescending { it.count }
        }.onEach { _byArea.value = it }.launchIn(componentScope)
    }

    @AssistedFactory
    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            onNavigate: (Screen) -> Unit,
        ): ProgressComponent
    }
}
