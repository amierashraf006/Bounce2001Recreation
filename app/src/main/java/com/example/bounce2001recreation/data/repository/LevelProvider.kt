package com.example.bounce2001recreation.data.repository


import com.example.bounce2001recreation.data.models.LevelMap
import com.example.bounce2001recreation.data.models.TileType

object LevelProvider {
    /**
     * Generates a mini sample map (e.g., 10 rows by 15 columns)
     * to serve as a testing environment for your team.
     */
    fun getDebugLevel(): LevelMap {
        val b = TileType.BRICK
        val e = TileType.EMPTY
        val s = TileType.SPIKE
        val r = TileType.GOLD_RING
        val x = TileType.LEVEL_EXIT

        val sampleGrid = listOf(
            listOf(b, b, b, b, b, b, b, b, b, b, b, b, b, b, b),
            listOf(b, e, e, e, e, e, e, e, e, e, e, e, e, r, b),
            listOf(b, e, e, e, e, e, e, e, e, e, e, e, e, e, b),
            listOf(b, e, e, b, b, b, e, e, e, e, b, b, b, e, b),
            listOf(b, e, e, e, e, e, e, e, e, e, e, e, e, e, b),
            listOf(b, e, e, e, s, s, s, e, e, e, e, e, e, e, b),
            listOf(b, b, e, e, b, b, b, e, e, e, b, b, e, e, b),
            listOf(b, e, e, e, e, e, e, e, e, e, e, e, e, x, b),
            listOf(b, b, b, b, b, b, b, b, b, b, b, b, b, b, b)
        )

        return LevelMap(
            id = 1,
            widthInTiles = sampleGrid[0].size,
            heightInTiles = sampleGrid.size,
            grid = sampleGrid
        )
    }
}
