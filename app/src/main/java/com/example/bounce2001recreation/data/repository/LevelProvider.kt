package com.example.bounce2001recreation.data.repository

import com.example.bounce2001recreation.data.models.LevelMap
import com.example.bounce2001recreation.data.models.TileType

object LevelProvider {

    const val TOTAL_LEVELS = 3

    fun getLevel(levelNumber: Int): LevelMap {
        return when (levelNumber) {
            1 -> getLevel1()
            2 -> getLevel2()
            3 -> getLevel3()
            else -> throw IllegalArgumentException(
                "Level $levelNumber does not exist."
            )
        }
    }

    fun getDebugLevel(): LevelMap = getLevel1()

    fun getLevel1(): LevelMap {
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
        val gsl = TileType.GRASSDIRT_SLANTED_LEFT
        val gsr = TileType.GRASSDIRT_SLANTED_RIGHT
        val gf = TileType.GRASSDIRT_FLOAT
        val gfr = TileType.GRASSDIRT_FLOAT_RIGHT
        val gfl = TileType.GRASSDIRT_FLOAT_LEFT

        val grid = listOf(
            listOf(tb, e, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, gfl, gfr, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, gf, gfr, e, gd, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, gfr, e, e, e, e, gu, e, e, e, e, e, e, e, tb),
            listOf(tb, r, e, e, e, gsl, b, gsr, e, e, e, e, e, x, tb),
            listOf(b, b, b, b, b, d, d, d, b, w, b, b, b, b, tb)
        )

        return LevelMap(
            id = 1,
            widthInTiles = grid[0].size,
            heightInTiles = grid.size,
            grid = grid
        )
    }

    fun getLevel2(): LevelMap {
        val b = TileType.BRICK
        val e = TileType.EMPTY
        val s = TileType.SPIKE
        val r = TileType.GOLD_RING
        val x = TileType.LEVEL_EXIT
        val d = TileType.DIRT
        val tb = TileType.TREEBARK
        val gf = TileType.GRASSDIRT_FLOAT
        val gfr = TileType.GRASSDIRT_FLOAT_RIGHT
        val gfl = TileType.GRASSDIRT_FLOAT_LEFT

        val grid = listOf(
            listOf(tb, e, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, e, e, r, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, gfl, gf, gfr, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, e, e, e, e, e, e, gfl, gf, gfr, e, tb),
            listOf(tb, e, gfl, gfr, e, e, e, e, e, e, e, e, r, e, tb),
            listOf(tb, e, e, e, e, e, e, s, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, e, e, b, b, b, e, e, e, e, e, tb),
            listOf(tb, e, e, r, e, s, d, d, d, s, e, e, e, x, tb),
            listOf(b, b, b, b, b, b, d, d, d, b, b, b, b, b, tb)
        )

        return LevelMap(
            id = 2,
            widthInTiles = grid[0].size,
            heightInTiles = grid.size,
            grid = grid
        )
    }

    fun getLevel3(): LevelMap {
        val b = TileType.BRICK
        val e = TileType.EMPTY
        val s = TileType.SPIKE
        val r = TileType.GOLD_RING
        val x = TileType.LEVEL_EXIT
        val w = TileType.WATER
        val tb = TileType.TREEBARK
        val gu = TileType.GRAVITY_UP
        val gd = TileType.GRAVITY_DOWN
        val gf = TileType.GRASSDIRT_FLOAT
        val gfr = TileType.GRASSDIRT_FLOAT_RIGHT
        val gfl = TileType.GRASSDIRT_FLOAT_LEFT

        val grid = listOf(
            listOf(tb, e, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, r, e, e, e, e, e, e, r, e, e, e, tb),
            listOf(tb, e, gfl, gf, gfr, e, e, gd, e, gfl, gf, gfr, e, e, tb),
            listOf(tb, e, e, e, e, e, e, e, e, e, e, e, e, e, tb),
            listOf(tb, e, e, e, e, gu, e, e, e, e, e, e, e, x, tb),
            listOf(tb, e, e, e, e, e, e, e, e, e, e, gfl, gf, gfr, tb),
            listOf(tb, e, e, s, e, e, e, s, e, e, e, e, e, e, tb),
            listOf(tb, e, r, b, e, e, e, b, e, e, r, e, e, e, tb),
            listOf(b, b, b, b, w, w, w, b, b, b, b, b, b, b, tb)
        )

        return LevelMap(
            id = 3,
            widthInTiles = grid[0].size,
            heightInTiles = grid.size,
            grid = grid
        )
    }
}
