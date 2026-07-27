
package com.musabadru.hijeans.feature.today.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.musabadru.hijeans.core.domain.chores.ChoreArea
import com.musabadru.hijeans.core.domain.chores.Difficulty
import com.musabadru.hijeans.core.domain.chores.LevelCurve
import com.musabadru.hijeans.core.domain.chores.RecurrenceType
import com.musabadru.hijeans.core.resources.Icons as HiJeanIcons
import com.musabadru.hijeans.core.resources.R
import com.musabadru.hijeans.core.resources.icons.Settings
import com.musabadru.hijeans.core.ui.chores.ChoreIcons
import com.musabadru.hijeans.core.ui.utils.helper.AppToastHost
import com.musabadru.hijeans.core.ui.utils.navigation.Screen
import com.musabadru.hijeans.feature.today.presentation.screenLogic.DoneChore
import com.musabadru.hijeans.feature.today.presentation.screenLogic.TodayComponent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayContent(
    component: TodayComponent
) {
    val overdue by component.overdueChores.collectAsState()
    val dueToday by component.dueTodayChores.collectAsState()
    val done by component.doneToday.collectAsState()
    val areas by component.areas.collectAsState()
    val progress by component.progress.collectAsState()
    val xpToday by component.xpEarnedToday.collectAsState()

    var showAddSheet by rememberSaveable { mutableStateOf(false) }

    val haptics = LocalHapticFeedback.current
    LaunchedEffect(component) {
        component.goalCelebrationEvents.collect {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            AppToastHost.showConfetti()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { component.onNavigate(Screen.Settings()) }) {
                        Icon(HiJeanIcons.Rounded.Settings, contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }) {
                Icon(Icons.Rounded.Add, contentDescription = "Add chore")
            }
        }
    ) { padding ->
        if (overdue.isEmpty() && dueToday.isEmpty() && done.isEmpty()) {
            EmptyState(modifier = Modifier.padding(padding).fillMaxSize())
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    GoalHeader(
                        xpToday = xpToday,
                        goalXp = component.dailyGoalXp,
                        streakDays = progress.currentStreakDays,
                        totalXp = progress.totalXp
                    )
                    Spacer(Modifier.height(8.dp))
                }

                if (overdue.isNotEmpty()) {
                    item { SectionTitle("Overdue") }
                    items(overdue, key = { "od_${it.id}" }) { chore ->
                        ChoreRow(
                            title = chore.title,
                            iconKey = chore.iconKey,
                            areaName = areas.find { it.id == chore.areaId }?.name,
                            xp = chore.difficulty.xp,
                            done = false,
                            onToggle = { component.completeChore(chore) }
                        )
                    }
                }

                if (dueToday.isNotEmpty()) {
                    item { SectionTitle("Due today") }
                    items(dueToday, key = { "dt_${it.id}" }) { chore ->
                        ChoreRow(
                            title = chore.title,
                            iconKey = chore.iconKey,
                            areaName = areas.find { it.id == chore.areaId }?.name,
                            xp = chore.difficulty.xp,
                            done = false,
                            onToggle = { component.completeChore(chore) }
                        )
                    }
                }

                if (done.isNotEmpty()) {
                    item { SectionTitle("Done today") }
                    items(done, key = { "done_${it.completion.id}" }) { entry ->
                        ChoreRow(
                            title = entry.chore.title,
                            iconKey = entry.chore.iconKey,
                            areaName = areas.find { it.id == entry.chore.areaId }?.name,
                            xp = entry.completion.xpAwarded,
                            done = true,
                            onToggle = { component.undoCompletion(entry) }
                        )
                    }
                }

                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    if (showAddSheet) {
        AddChoreSheet(
            areas = areas,
            onDismiss = { showAddSheet = false },
            onConfirm = { title, areaId, iconKey, difficulty, recurrenceType ->
                component.addChore(title, areaId, iconKey, difficulty, recurrenceType)
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("No chores yet", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "Tap + to add your first one",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GoalHeader(xpToday: Int, goalXp: Int, streakDays: Int, totalXp: Int) {
    val level = remember(totalXp) { LevelCurve.levelFor(totalXp) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { (xpToday.toFloat() / goalXp.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.height(56.dp),
                )
                Text("$xpToday", style = MaterialTheme.typography.labelLarge)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Level $level", style = MaterialTheme.typography.titleMedium)
                Text(
                    "$xpToday / $goalXp XP today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (streakDays > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Text(" $streakDays", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun ChoreRow(
    title: String,
    iconKey: String,
    areaName: String?,
    xp: Int,
    done: Boolean,
    onToggle: () -> Unit,
) {
    ListItem(
        headlineContent = {
            Text(
                title,
                textDecoration = if (done) TextDecoration.LineThrough else null
            )
        },
        supportingContent = areaName?.let { { Text("$it · $xp XP") } },
        leadingContent = {
            Icon(ChoreIcons.resolve(iconKey), contentDescription = null)
        },
        trailingContent = {
            IconButton(onClick = onToggle) {
                Icon(
                    if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (done) "Undo" else "Complete",
                    tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddChoreSheet(
    areas: List<ChoreArea>,
    onDismiss: () -> Unit,
    onConfirm: (String, Long, String, Difficulty, RecurrenceType) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    var title by rememberSaveable { mutableStateOf("") }
    var selectedArea by remember(areas) { mutableStateOf(areas.firstOrNull()) }
    var difficulty by rememberSaveable { mutableStateOf(Difficulty.EASY) }
    var recurrence by rememberSaveable { mutableStateOf(RecurrenceType.DAILY) }
    var areaMenuExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("New chore", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            Box {
                OutlinedTextField(
                    value = selectedArea?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Room") },
                    trailingIcon = {
                        IconButton(onClick = { areaMenuExpanded = true }) {
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { areaMenuExpanded = true }
                )
                DropdownMenu(
                    expanded = areaMenuExpanded,
                    onDismissRequest = { areaMenuExpanded = false }
                ) {
                    areas.forEach { area ->
                        DropdownMenuItem(
                            text = { Text(area.name) },
                            onClick = {
                                selectedArea = area
                                areaMenuExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            Text("Difficulty", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                Difficulty.entries.forEachIndexed { index, d ->
                    SegmentedButton(
                        selected = difficulty == d,
                        onClick = { difficulty = d },
                        shape = SegmentedButtonDefaults.itemShape(index, Difficulty.entries.size)
                    ) {
                        Text("${d.name.lowercase().replaceFirstChar(Char::uppercase)} (${d.xp})")
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            Text("Repeats", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            val repeatOptions = listOf(RecurrenceType.DAILY, RecurrenceType.WEEKLY, RecurrenceType.MONTHLY, RecurrenceType.ONCE)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                repeatOptions.forEachIndexed { index, r ->
                    SegmentedButton(
                        selected = recurrence == r,
                        onClick = { recurrence = r },
                        shape = SegmentedButtonDefaults.itemShape(index, repeatOptions.size)
                    ) {
                        Text(r.name.lowercase().replaceFirstChar(Char::uppercase))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))

            TextButton(
                onClick = {
                    selectedArea?.let { area ->
                        onConfirm(title, area.id, area.iconKey, difficulty, recurrence)
                    }
                },
                enabled = title.isNotBlank() && selectedArea != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add chore")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
