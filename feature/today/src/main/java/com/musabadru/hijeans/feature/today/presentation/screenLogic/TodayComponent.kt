
package com.musabadru.hijeans.feature.today.presentation.screenLogic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import com.arkivanov.decompose.ComponentContext
import com.musabadru.hijeans.core.domain.chores.AreaRepository
import com.musabadru.hijeans.core.domain.chores.Chore
import com.musabadru.hijeans.core.domain.chores.ChoreArea
import com.musabadru.hijeans.core.domain.chores.ChoreRepository
import com.musabadru.hijeans.core.domain.chores.Completion
import com.musabadru.hijeans.core.domain.chores.CompletionRepository
import com.musabadru.hijeans.core.domain.chores.Difficulty
import com.musabadru.hijeans.core.domain.chores.Progress
import com.musabadru.hijeans.core.domain.chores.ProgressRepository
import com.musabadru.hijeans.core.domain.chores.Recurrence
import com.musabadru.hijeans.core.domain.chores.RecurrenceCalculator
import com.musabadru.hijeans.core.domain.chores.RecurrenceType
import com.musabadru.hijeans.core.domain.chores.StreakCalculator
import com.musabadru.hijeans.core.domain.coroutines.DispatchersHolder
import com.musabadru.hijeans.core.settings.domain.SettingsManager
import com.musabadru.hijeans.core.ui.utils.BaseComponent
import com.musabadru.hijeans.core.ui.utils.navigation.Screen
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DoneChore(
    val completion: Completion,
    val chore: Chore,
)

class TodayComponent @AssistedInject internal constructor(
    @Assisted componentContext: ComponentContext,
    @Assisted val onNavigate: (Screen) -> Unit,
    private val choreRepository: ChoreRepository,
    private val areaRepository: AreaRepository,
    private val completionRepository: CompletionRepository,
    private val progressRepository: ProgressRepository,
    private val settingsManager: SettingsManager,
    dispatchersHolder: DispatchersHolder,
) : BaseComponent(dispatchersHolder, componentContext) {

    private val zone = ZoneId.systemDefault()
    private fun today(): LocalDate = LocalDate.now(zone)
    private fun startOfDay(date: LocalDate): Instant = date.atStartOfDay(zone).toInstant()

    private val _overdueChores = MutableStateFlow<List<Chore>>(emptyList())
    val overdueChores: StateFlow<List<Chore>> = _overdueChores.asStateFlow()

    private val _dueTodayChores = MutableStateFlow<List<Chore>>(emptyList())
    val dueTodayChores: StateFlow<List<Chore>> = _dueTodayChores.asStateFlow()

    private val _doneToday = MutableStateFlow<List<DoneChore>>(emptyList())
    val doneToday: StateFlow<List<DoneChore>> = _doneToday.asStateFlow()

    private val _areas = MutableStateFlow<List<ChoreArea>>(emptyList())
    val areas: StateFlow<List<ChoreArea>> = _areas.asStateFlow()

    private val _progress = MutableStateFlow(Progress())
    val progress: StateFlow<Progress> = _progress.asStateFlow()

    private val _dailyGoalXp = mutableStateOf(50)
    val dailyGoalXp: Int by _dailyGoalXp

    private val _xpEarnedToday = MutableStateFlow(0)
    val xpEarnedToday: StateFlow<Int> = _xpEarnedToday.asStateFlow()

    private val _goalCelebrationEvents = Channel<Unit>(Channel.BUFFERED)
    val goalCelebrationEvents: Flow<Unit> = _goalCelebrationEvents.receiveAsFlow()

    init {
        componentScope.launch {
            areaRepository.seedDefaultsIfEmpty()
        }

        settingsManager.settingsState
            .onEach { _dailyGoalXp.value = it.dailyGoalXp }
            .launchIn(componentScope)

        areaRepository.observeAreas()
            .onEach { _areas.value = it }
            .launchIn(componentScope)

        progressRepository.observeProgress()
            .onEach { _progress.value = it }
            .launchIn(componentScope)

        choreRepository.observeChoresDueBy(today())
            .onEach { chores ->
                val now = today()
                _overdueChores.value = chores.filter { it.nextDueOn.isBefore(now) }
                _dueTodayChores.value = chores.filter { it.nextDueOn.isEqual(now) }
            }
            .launchIn(componentScope)

        combine(
            completionRepository.observeCompletionsBetween(startOfDay(today()), startOfDay(today().plusDays(1))),
            choreRepository.observeActiveChores()
        ) { completions, chores ->
            val choresById = chores.associateBy { it.id }
            _xpEarnedToday.value = completions.sumOf { it.xpAwarded }
            completions.mapNotNull { completion ->
                choresById[completion.choreId]?.let { DoneChore(completion, it) }
            }.sortedByDescending { it.completion.completedAt }
        }.onEach { _doneToday.value = it }.launchIn(componentScope)
    }

    fun completeChore(chore: Chore) {
        componentScope.launch {
            val dueOn = chore.nextDueOn
            val xp = chore.difficulty.xp

            completionRepository.recordCompletion(
                Completion(choreId = chore.id, completedAt = Instant.now(), dueOn = dueOn, xpAwarded = xp)
            )

            val nextDue = RecurrenceCalculator.nextDueDate(chore.recurrence, dueOn)
            choreRepository.setNextDueOn(chore.id, nextDue)

            val goalXp = dailyGoalXp
            val xpBefore = _xpEarnedToday.value
            val goalMetBefore = xpBefore >= goalXp
            val goalMetNow = (xpBefore + xp) >= goalXp

            var updated = _progress.value.copy(totalXp = _progress.value.totalXp + xp)
            if (goalMetNow && !goalMetBefore) {
                updated = StreakCalculator.advance(updated, today())
                _goalCelebrationEvents.trySend(Unit)
            }
            progressRepository.updateProgress(updated)
        }
    }

    fun undoCompletion(done: DoneChore) {
        componentScope.launch {
            completionRepository.undoCompletion(done.completion.id)
            choreRepository.setNextDueOn(done.chore.id, done.completion.dueOn)
            val updated = _progress.value.copy(
                totalXp = (_progress.value.totalXp - done.completion.xpAwarded).coerceAtLeast(0)
            )
            progressRepository.updateProgress(updated)
        }
    }

    fun addChore(
        title: String,
        areaId: Long,
        iconKey: String,
        difficulty: Difficulty,
        recurrenceType: RecurrenceType,
    ) {
        if (title.isBlank()) return
        componentScope.launch {
            choreRepository.upsert(
                Chore(
                    title = title.trim(),
                    iconKey = iconKey,
                    areaId = areaId,
                    recurrence = Recurrence(type = recurrenceType),
                    difficulty = difficulty,
                    nextDueOn = today(),
                )
            )
        }
    }

    @AssistedFactory
    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            onNavigate: (Screen) -> Unit,
        ): TodayComponent
    }
}
