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
        val w = TileType.WATER
        val d = TileType.DIRT
        val tb = TileType.TREEBARK
        val gu = TileType.GRAVITY_UP
        val gd = TileType.GRAVITY_DOWN
        val ip = TileType.INFLATE_PUMP
        val dp = TileType.DEFLATE_PUMP
        val gsl = TileType.GRASSDIRT_SLANTED_LEFT
        val gsr = TileType.GRASSDIRT_SLANTED_RIGHT
        val gf = TileType.GRASSDIRT_FLOAT
        val gfr = TileType.GRASSDIRT_FLOAT_RIGHT
        val gfl = TileType.GRASSDIRT_FLOAT_LEFT


        val sampleGrid = listOf(
            listOf(tb, e, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, gu, w, gd, e, e, e, e, ip, dp, b, e, tb),
            listOf(tb, e, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, e, e, e, e, e, gfl, gf, gfr, e, e, tb),
            listOf(tb, gfr, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, r, e, e, gsl, b, gsr, e, e, e, e, e, e, x, tb),
            listOf(b, b, b, b, d, d, d, b, b, b, b, b, b, b, tb)
        )

        return LevelMap(
            id = 1,
            widthInTiles = sampleGrid[0].size,
            heightInTiles = sampleGrid.size,
            grid = sampleGrid
        )
    }
}
