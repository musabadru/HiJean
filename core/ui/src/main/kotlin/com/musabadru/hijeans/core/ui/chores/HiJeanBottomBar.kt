
package com.musabadru.hijeans.core.ui.chores

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.musabadru.hijeans.core.resources.Icons as HiJeanIcons
import com.musabadru.hijeans.core.resources.icons.Settings
import com.musabadru.hijeans.core.ui.utils.navigation.Screen

private data class BottomBarTab(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
)

private val tabs = listOf(
    BottomBarTab(Screen.Main, "Today", Icons.Rounded.Today),
    BottomBarTab(Screen.Chores, "Chores", Icons.Rounded.Checklist),
    BottomBarTab(Screen.Progress, "Progress", Icons.Rounded.BarChart),
    BottomBarTab(Screen.Settings(), "Settings", HiJeanIcons.Rounded.Settings),
)

@Composable
fun HiJeanBottomBar(
    current: Screen,
    onNavigate: (Screen) -> Unit,
) {
    NavigationBar {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = current::class == tab.screen::class,
                onClick = { onNavigate(tab.screen) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) }
            )
        }
    }
}
