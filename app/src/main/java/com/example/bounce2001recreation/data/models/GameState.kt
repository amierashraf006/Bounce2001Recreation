package com.example.bounce2001recreation.data.models

enum class GameStatus {
    MAIN_MENU, PLAYING, PAUSED, GAME_OVER, LEVEL_COMPLETE
}

data class GameState(
    val status: GameStatus = GameStatus.MAIN_MENU,
    val ball: BallState = BallState(),
    val currentLevel: LevelMap? = null,
    val ringsRemaining: Int = 0,
    val score: Int = 0,
    val lives: Int = 3,
    val exitLocked: Boolean = false
)