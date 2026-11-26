package com.example.bounce2001recreation.data.models

enum class TileType {
    EMPTY,          // Passable air space
    BRICK,          // Solid obstacle
    SPIKE,          // Hazard (loses a life)
    WATER,          // Fluid physics zones
    GRAVITY_UP,     // Hoop that flips gravity upward
    GRAVITY_DOWN,   // Hoop that restores normal gravity
    INFLATE_PUMP,   // Makes the ball big
    DEFLATE_PUMP,   // Makes the ball small
    GOLD_RING,      // Level objective collectible
    LEVEL_EXIT,     // Opened door to finish the map
    GRASSDIRT_FLOAT,
    GRASSDIRT_FLOAT_LEFT,
    GRASSDIRT_FLOAT_RIGHT,
    GRASSDIRT_SLANTED_LEFT,
    GRASSDIRT_SLANTED_RIGHT,
    TREEBARK,
    DIRT
}