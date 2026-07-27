
package com.musabadru.hijeans.core.data.chores

import com.musabadru.hijeans.core.domain.chores.AreaRepository
import com.musabadru.hijeans.core.domain.chores.ChoreArea
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class AreaRepositoryImpl @Inject constructor(
    private val dao: AreaDao,
) : AreaRepository {

    override fun observeAreas(): Flow<List<ChoreArea>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun upsert(area: ChoreArea): Long = dao.upsert(area.toEntity())

    override suspend fun seedDefaultsIfEmpty() {
        if (dao.count() > 0) return
        dao.insertAll(DEFAULT_AREAS.map { it.toEntity() })
    }

    companion object {
        /** [ChoreArea.colorSeed] is a hue in degrees (0-360), used to derive tonal container colors. */
        private val DEFAULT_AREAS = listOf(
            ChoreArea(name = "Kitchen", iconKey = "kitchen", colorSeed = 25),
            ChoreArea(name = "Bathroom", iconKey = "bathroom", colorSeed = 200),
            ChoreArea(name = "Bedroom", iconKey = "bedroom", colorSeed = 260),
            ChoreArea(name = "Living Room", iconKey = "living_room", colorSeed = 140),
            ChoreArea(name = "Laundry", iconKey = "laundry", colorSeed = 320),
            ChoreArea(name = "Outdoor", iconKey = "outdoor", colorSeed = 95),
        )
    }
}
