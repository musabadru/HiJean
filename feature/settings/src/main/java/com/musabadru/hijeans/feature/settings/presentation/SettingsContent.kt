
package com.musabadru.hijeans.feature.settings.presentation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musabadru.hijeans.core.resources.Icons
import com.musabadru.hijeans.core.resources.icons.ArrowBack
import com.musabadru.hijeans.core.settings.domain.model.NightMode
import com.musabadru.hijeans.core.ui.chores.HiJeanBottomBar
import com.musabadru.hijeans.core.ui.utils.navigation.Screen
import com.musabadru.hijeans.feature.settings.presentation.screenLogic.SettingsComponent
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    component: SettingsComponent
) {
    val state = component.settingsState

    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* user's choice is reflected next time a reminder fires */ }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    component.onGoBack?.let { goBack ->
                        IconButton(onClick = goBack) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        },
        bottomBar = {
            HiJeanBottomBar(current = Screen.Settings(), onNavigate = component.onNavigate)
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            item {
                Text(
                    text = "Goal & reminders",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(16.dp)
                )
            }
            item {
                ListItem(
                    headlineContent = { Text("Daily XP goal") },
                    supportingContent = {
                        Column {
                            Text("${state.dailyGoalXp} XP")
                            Slider(
                                value = state.dailyGoalXp.toFloat(),
                                onValueChange = { component.setDailyGoalXp(it.roundToInt()) },
                                valueRange = 10f..200f,
                                steps = 18,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                )
            }
            item {
                ListItem(
                    headlineContent = { Text("Daily reminder") },
                    supportingContent = { Text("Nudge me if I haven't hit my goal") },
                    trailingContent = {
                        Switch(
                            checked = state.reminderEnabled,
                            onCheckedChange = { enabled ->
                                component.toggleReminderEnabled()
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        )
                    }
                )
            }
            if (state.reminderEnabled) {
                item {
                    ListItem(
                        headlineContent = { Text("Reminder time") },
                        supportingContent = {
                            Text("%02d:%02d".format(state.reminderHour, state.reminderMinute))
                        },
                        modifier = Modifier.clickable { showTimePicker = true }
                    )
                }
            }
            item {
                ListItem(
                    headlineContent = { Text("Streak alerts") },
                    supportingContent = { Text("Warn me before my streak breaks") },
                    trailingContent = {
                        Switch(
                            checked = state.streakAlertsEnabled,
                            onCheckedChange = { component.toggleStreakAlertsEnabled() }
                        )
                    }
                )
            }

            item {
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(16.dp)
                )
            }
            item {
                ListItem(
                    headlineContent = { Text("Dark theme") },
                    supportingContent = { Text(state.nightMode::class.simpleName ?: "System") },
                    trailingContent = {
                        Switch(
                            checked = state.nightMode == NightMode.Dark,
                            onCheckedChange = {
                                component.setNightMode(if (it) NightMode.Dark else NightMode.Light)
                            }
                        )
                    }
                )
            }
            item {
                ListItem(
                    headlineContent = { Text("Dynamic color") },
                    supportingContent = { Text("Match your wallpaper (Android 12+)") },
                    trailingContent = {
                        Switch(
                            checked = state.isDynamicColors,
                            onCheckedChange = { component.toggleDynamicColors() }
                        )
                    }
                )
            }
            item {
                ListItem(
                    headlineContent = { Text("AMOLED black") },
                    trailingContent = {
                        Switch(
                            checked = state.isAmoledMode,
                            onCheckedChange = { component.toggleAmoledMode() }
                        )
                    }
                )
            }
            item {
                ListItem(
                    headlineContent = { Text("Confetti celebrations") },
                    trailingContent = {
                        Switch(
                            checked = state.isConfettiEnabled,
                            onCheckedChange = { component.toggleConfettiEnabled() }
                        )
                    }
                )
            }
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = state.reminderHour,
            initialMinute = state.reminderMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        component.setReminderTime(timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
            text = { TimePicker(state = timePickerState) }
        )
    }
}
