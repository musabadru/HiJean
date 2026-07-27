
package com.musabadru.hijeans.feature.chores.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.foundation.clickable
import com.musabadru.hijeans.core.domain.chores.Chore
import com.musabadru.hijeans.core.domain.chores.ChoreArea
import com.musabadru.hijeans.core.domain.chores.Difficulty
import com.musabadru.hijeans.core.domain.chores.RecurrenceType
import com.musabadru.hijeans.core.ui.chores.ChoreIcons
import com.musabadru.hijeans.core.ui.chores.HiJeanBottomBar
import com.musabadru.hijeans.core.ui.utils.navigation.Screen
import com.musabadru.hijeans.feature.chores.presentation.screenLogic.ChoresComponent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChoresContent(
    component: ChoresComponent
) {
    val groups by component.groups.collectAsState()
    val areas by component.areas.collectAsState()
    var editingChore by rememberSaveable { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Chores") }) },
        bottomBar = {
            HiJeanBottomBar(current = Screen.Chores, onNavigate = component.onNavigate)
        }
    ) { padding ->
        if (groups.isEmpty()) {
            Box(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No chores yet", style = MaterialTheme.typography.titleMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                groups.forEach { group ->
                    item {
                        Text(
                            text = group.area.name,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    items(group.chores, key = { it.id }) { chore ->
                        ListItem(
                            headlineContent = { Text(chore.title) },
                            supportingContent = {
                                Text("${chore.difficulty.xp} XP · ${chore.recurrence.type.name.lowercase()}")
                            },
                            leadingContent = {
                                Icon(ChoreIcons.resolve(chore.iconKey), contentDescription = null)
                            },
                            trailingContent = {
                                IconButton(onClick = { component.archiveChore(chore) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Archive")
                                }
                            },
                            modifier = Modifier.clickable { editingChore = chore.id }
                        )
                    }
                }
            }
        }
    }

    val choreBeingEdited = groups
        .flatMap { it.chores }
        .find { it.id == editingChore }

    if (choreBeingEdited != null) {
        EditChoreSheet(
            chore = choreBeingEdited,
            areas = areas,
            onDismiss = { editingChore = null },
            onConfirm = { title, areaId, difficulty, recurrenceType ->
                component.updateChore(choreBeingEdited, title, areaId, difficulty, recurrenceType)
                editingChore = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditChoreSheet(
    chore: Chore,
    areas: List<ChoreArea>,
    onDismiss: () -> Unit,
    onConfirm: (String, Long, Difficulty, RecurrenceType) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    var title by rememberSaveable(chore.id) { mutableStateOf(chore.title) }
    var selectedArea by remember(chore.id, areas) {
        mutableStateOf(areas.find { it.id == chore.areaId } ?: areas.firstOrNull())
    }
    var difficulty by rememberSaveable(chore.id) { mutableStateOf(chore.difficulty) }
    var recurrence by rememberSaveable(chore.id) { mutableStateOf(chore.recurrence.type) }
    var areaMenuExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Edit chore", style = MaterialTheme.typography.titleLarge)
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
            Spacer(Modifier.height(16.dp))

            TextButton(
                onClick = {
                    selectedArea?.let { area ->
                        onConfirm(title, area.id, difficulty, recurrence)
                    }
                },
                enabled = title.isNotBlank() && selectedArea != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
