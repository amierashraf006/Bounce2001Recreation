package com.example.bounce2001recreation.data.models

data class LevelMap(
    val id: Int,
    val widthInTiles: Int,
    val heightInTiles: Int,
    // Two-dimensional grid representing rows and columns of the map layout
    val grid: List<List<TileType>>
)