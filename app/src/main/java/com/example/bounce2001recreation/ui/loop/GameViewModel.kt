
package com.example.bounce2001recreation.ui.loop

import androidx.lifecycle.ViewModel
import com.example.bounce2001recreation.data.models.BallState
import com.example.bounce2001recreation.data.models.GameState
import com.example.bounce2001recreation.data.models.GameStatus
import com.example.bounce2001recreation.data.models.TileType
import com.example.bounce2001recreation.data.repository.LevelProvider
import com.example.bounce2001recreation.physics.Engine2D
import com.example.bounce2001recreation.ui.audio.SoundManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class GameViewModel : ViewModel() {

    var isLevelSelectionOpen: Boolean by mutableStateOf(false)
        private set
    val tileSize = 64f

    // Tracks the currently active level
    private var currentLevelNumber = 1

    private val _gameState =
        MutableStateFlow(createLevelState(1))

    val gameState: StateFlow<GameState> =
        _gameState.asStateFlow()

    private var isMovingLeft = false
    private var isMovingRight = false
    private var jumpRequested = false

    // ==========================================
    // LEVEL INITIALIZATION
    // ==========================================

    private fun createLevelState(
        levelNumber: Int,
        status: GameStatus = GameStatus.MAIN_MENU,
        score: Int = 0,
        lives: Int = 3
    ): GameState {

        val levelMap = LevelProvider.getLevel(levelNumber)

        val ringCount = levelMap.grid
            .flatten()
            .count { it == TileType.GOLD_RING }

        val startBall = BallState(
            xX = tileSize * 1.5f,
            yY = tileSize * 1.5f,
            radius = 20f
        )

        return GameState(
            status = status,
            ball = startBall,
            currentLevel = levelMap,
            ringsRemaining = ringCount,
            score = score,
            lives = lives
        )
    }

    private fun resetMovement() {
        isMovingLeft = false
        isMovingRight = false
        jumpRequested = false
    }

    // ==========================================
    // LEVEL MANAGEMENT
    // ==========================================

    fun loadLevel(levelNumber: Int) {

        require(
            levelNumber in 1..LevelProvider.TOTAL_LEVELS
        ) {
            "Invalid level number: $levelNumber"
        }

        resetMovement()

        currentLevelNumber = levelNumber

        _gameState.value = createLevelState(
            levelNumber = currentLevelNumber,
            status = GameStatus.PLAYING
        )
    }

    fun openLevelSelection() {
        isLevelSelectionOpen = true
    }

    fun closeLevelSelection() {
        isLevelSelectionOpen = false
    }

    fun advanceToNextLevel() {

        if (_gameState.value.status != GameStatus.LEVEL_COMPLETE) {
            return
        }

        resetMovement()

        // Check whether all levels have been completed
        if (currentLevelNumber >= LevelProvider.TOTAL_LEVELS) {

            // Return to the main menu after the final level
            currentLevelNumber = 1

            _gameState.update {
                it.copy(status = GameStatus.MAIN_MENU)
            }

            return
        }

        // Move to the next level
        currentLevelNumber++

        val previousState = _gameState.value

        _gameState.value = createLevelState(
            levelNumber = currentLevelNumber,
            status = GameStatus.PLAYING,
            score = previousState.score,
            lives = previousState.lives
        )
    }

    // ==========================================
    // MENU & GAME TRANSITIONS
    // ==========================================

    fun pauseGame() {

        if (_gameState.value.status == GameStatus.PLAYING) {

            isMovingLeft = false
            isMovingRight = false

            _gameState.update {
                it.copy(status = GameStatus.PAUSED)
            }
        }
    }

    fun resumeGame() {

        if (_gameState.value.status == GameStatus.PAUSED) {

            _gameState.update {
                it.copy(status = GameStatus.PLAYING)
            }
        }
    }

    fun restartLevel() {

        val previousState = _gameState.value

        resetMovement()

        // Reload the current level, not Level 1
        _gameState.value = createLevelState(
            levelNumber = currentLevelNumber,
            status = GameStatus.PLAYING,
            score = previousState.score,
            lives = previousState.lives.coerceAtLeast(1)
        )
    }

    fun restartGame() {
        resetMovement()

        _gameState.value = createLevelState(
            levelNumber = currentLevelNumber,
            status = GameStatus.PLAYING,
            score = 0,
            lives = 3
        )
    }

    fun returnToMainMenu() {
        _gameState.update { currentState ->
            currentState.copy(status = GameStatus.MAIN_MENU)
        }
    }
    // ==========================================
    // PLAYER INPUT
    // ==========================================

    fun setMoveLeft(active: Boolean) {
        isMovingLeft = active
    }

    fun setMoveRight(active: Boolean) {
        isMovingRight = active
    }

    fun triggerJump() {

        jumpRequested = true

        SoundManager.playJump()
    }

    // ==========================================
    // GAME LOOP
    // ==========================================

    fun onFrameTick(deltaTime: Float) {

        if (_gameState.value.status != GameStatus.PLAYING) {
            return
        }

        _gameState.update { currentState ->

            val physicsResult = Engine2D.updateBall(
                oldState = currentState.ball,
                deltaTime = deltaTime,
                moveLeft = isMovingLeft,
                moveRight = isMovingRight,
                attemptJump = jumpRequested,
                levelMap = currentState.currentLevel,
                tileSize = tileSize
            )

            jumpRequested = false

            // ==================================
            // 1. SPIKE COLLISION
            // ==================================

            if (physicsResult.hitSpike) {

                SoundManager.playPop()

                val remainingLives = currentState.lives - 1

                isMovingLeft = false
                isMovingRight = false

                return@update if (remainingLives <= 0) {

                    currentState.copy(
                        lives = 0,
                        status = GameStatus.GAME_OVER
                    )

                } else {

                    currentState.copy(
                        lives = remainingLives,
                        ball = BallState(
                            xX = tileSize * 1.5f,
                            yY = tileSize * 1.5f,
                            radius = 20f
                        )
                    )
                }
            }

            // ==================================
            // 2. RING COLLECTION
            // ==================================

            var updatedMap = currentState.currentLevel
            var updatedRings = currentState.ringsRemaining
            var updatedScore = currentState.score

            if (
                physicsResult.collectedRings.isNotEmpty()
                && updatedMap != null
            ) {

                SoundManager.playRing()

                val newGrid = updatedMap.grid.mapIndexed {
                        rowIndex, row ->

                    row.mapIndexed { colIndex, tile ->

                        if (
                            (rowIndex to colIndex)
                            in physicsResult.collectedRings
                        ) {
                            TileType.EMPTY
                        } else {
                            tile
                        }
                    }
                }

                updatedMap = updatedMap.copy(
                    grid = newGrid
                )

                updatedRings = (
                        updatedRings -
                                physicsResult.collectedRings.size
                        ).coerceAtLeast(0)

                updatedScore +=
                    physicsResult.collectedRings.size * 500
            }

            // ==================================
            // 3. LEVEL EXIT
            // ==================================

            val nextStatus = if (
                physicsResult.reachedExit &&
                updatedRings == 0
            ) {

                SoundManager.playLevelComplete()

                GameStatus.LEVEL_COMPLETE

            } else {

                currentState.status
            }

            // ==================================
            // 4. UPDATED GAME STATE
            // ==================================

            currentState.copy(
                status = nextStatus,
                ball = physicsResult.updatedBall,
                currentLevel = updatedMap,
                ringsRemaining = updatedRings,
                score = updatedScore
            )
        }
    }
}
