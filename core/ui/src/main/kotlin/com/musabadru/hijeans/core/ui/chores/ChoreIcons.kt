
package com.musabadru.hijeans.core.ui.chores

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.KingBed
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.material.icons.rounded.Bathtub
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Stable string keys resolve to icons here rather than being stored as drawable/resource IDs
 * directly, so entities, the icon picker, and notifications all share one source of truth.
 */
object ChoreIcons {

    const val DEFAULT_KEY = "general"

    private val icons: Map<String, ImageVector> = mapOf(
        "kitchen" to Icons.Rounded.Kitchen,
        "bathroom" to Icons.Rounded.Bathtub,
        "bedroom" to Icons.Rounded.KingBed,
        "living_room" to Icons.Rounded.Weekend,
        "laundry" to Icons.Rounded.LocalLaundryService,
        "outdoor" to Icons.Rounded.Yard,
        "dishes" to Icons.Rounded.LocalDining,
        "trash" to Icons.Rounded.DeleteSweep,
        "cleaning" to Icons.Rounded.CleaningServices,
        "pet" to Icons.Rounded.Pets,
        "plant" to Icons.Rounded.LocalFlorist,
        "grocery" to Icons.Rounded.ShoppingCart,
        "car" to Icons.Rounded.DirectionsCar,
        "clothes" to Icons.Rounded.Checkroom,
        DEFAULT_KEY to Icons.Rounded.Checklist,
    )

    val entries: List<String> = icons.keys.toList()

    fun resolve(key: String?): ImageVector = icons[key] ?: icons.getValue(DEFAULT_KEY)
}
