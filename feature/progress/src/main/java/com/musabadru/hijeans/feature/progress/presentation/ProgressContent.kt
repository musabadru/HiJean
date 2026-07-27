
package com.musabadru.hijeans.feature.progress.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.musabadru.hijeans.core.ui.chores.HiJeanBottomBar
import com.musabadru.hijeans.core.ui.utils.navigation.Screen
import com.musabadru.hijeans.feature.progress.presentation.screenLogic.ProgressComponent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressContent(
    component: ProgressComponent
) {
    val progress by component.progress.collectAsState()
    val lastWeek by component.lastWeek.collectAsState()
    val totalCompleted by component.totalCompleted.collectAsState()
    val byArea by component.byArea.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Progress") }) },
        bottomBar = {
            HiJeanBottomBar(current = Screen.Progress, onNavigate = component.onNavigate)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Level ${component.level}", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "${component.xpIntoLevel} / ${component.xpIntoLevel + component.xpToNextLevel} XP to next level",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.height(28.dp)
                            )
                            Text(
                                " ${progress.currentStreakDays}",
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Longest streak: ${progress.longestStreakDays} days · ${progress.freezesAvailable} freeze${if (progress.freezesAvailable == 1) "" else "s"} available",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Last 7 days", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(12.dp))
                        val maxXp = (lastWeek.maxOfOrNull { it.xp } ?: 0).coerceAtLeast(1)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            lastWeek.forEach { day ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.BottomCenter) {
                                        Box(
                                            modifier = Modifier
                                                .width(20.dp)
                                                .height((80 * day.xp / maxXp).dp.coerceAtLeast(2.dp))
                                                .clip(MaterialTheme.shapes.small)
                                                .background(
                                                    if (day.xp > 0) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(day.label, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Completed $totalCompleted chores this week",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            if (byArea.isNotEmpty()) {
                item {
                    Text(
                        "By room",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(byArea) { entry ->
                    ListItem(
                        headlineContent = { Text(entry.areaName) },
                        trailingContent = { Text("${entry.count}") }
                    )
                }
            }
        }
    }
}
