package com.example.bounce2001recreation.ui.loop

import androidx.lifecycle.ViewModel
import com.example.bounce2001recreation.data.models.BallState
import com.example.bounce2001recreation.data.models.GameState
import com.example.bounce2001recreation.data.models.GameStatus
import com.example.bounce2001recreation.data.models.TileType
import com.example.bounce2001recreation.data.repository.LevelProvider
import com.example.bounce2001recreation.physics.Engine2D
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {

    val tileSize = 64f

    private val _gameState = MutableStateFlow(createInitialState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private var isMovingLeft = false
    private var isMovingRight = false
    private var jumpRequested = false

    private fun createInitialState(): GameState {
        val debugMap = LevelProvider.getDebugLevel()
        val ringCount = debugMap.grid.flatten().count { it == TileType.GOLD_RING }

        val startBall = BallState(
            xX = tileSize * 1.5f,
            yY = tileSize * 1.5f,
            radius = 20f
        )

        return GameState(
            status = GameStatus.MAIN_MENU, // Starts on Main Menu (change to PLAYING if testing directly)
            ball = startBall,
            currentLevel = debugMap,
            ringsRemaining = ringCount
        )
    }

    // --- Input Callbacks (Dev 3 GameControls) ---
    fun setMoveLeft(active: Boolean) {
        isMovingLeft = active
    }

    fun setMoveRight(active: Boolean) {
        isMovingRight = active
    }

    fun triggerJump() {
        jumpRequested = true
    }

    // --- Menu & Pause Transitions (Dev 3 GameHud & GameMenus) ---
    fun startGame() {
        _gameState.update { it.copy(status = GameStatus.PLAYING) }
    }

    fun pauseGame() {
        if (_gameState.value.status == GameStatus.PLAYING) {
            isMovingLeft = false
            isMovingRight = false
            _gameState.update { it.copy(status = GameStatus.PAUSED) }
        }
    }

    fun resumeGame() {
        if (_gameState.value.status == GameStatus.PAUSED) {
            _gameState.update { it.copy(status = GameStatus.PLAYING) }
        }
    }

    fun restartLevel() {
        isMovingLeft = false
        isMovingRight = false
        jumpRequested = false
        _gameState.value = createInitialState().copy(status = GameStatus.PLAYING)
    }

    // --- Frame Ticker Update (Driven by MainActivity) ---
    fun onFrameTick(deltaTime: Float) {
        if (_gameState.value.status != GameStatus.PLAYING) return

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

            // 1. Spike Collision -> Lose 1 life & respawn at start (or Game Over)
            if (physicsResult.hitSpike) {
                val remainingLives = currentState.lives - 1
                com.example.bounce2001recreation.ui.audio.SoundManager.playPop()
                isMovingLeft = false
                isMovingRight = false

                return@update if (remainingLives <= 0) {
                    currentState.copy(lives = 0, status = GameStatus.GAME_OVER)
                } else {
                    currentState.copy(
                        lives = remainingLives,
                        ball = BallState(xX = tileSize * 1.5f, yY = tileSize * 1.5f, radius = 20f)
                    )
                }
            }

            // 2. Ring Collection -> Remove collected rings from map, update counter & score
            var updatedMap = currentState.currentLevel
            var updatedRings = currentState.ringsRemaining
            var updatedScore = currentState.score


            if (physicsResult.collectedRings.isNotEmpty() && updatedMap != null) {
                val newGrid = updatedMap.grid.mapIndexed { rowIdx, row ->
                    row.mapIndexed { colIdx, tile ->
                        if ((rowIdx to colIdx) in physicsResult.collectedRings) TileType.EMPTY else tile
                    }
                }
                updatedMap = updatedMap.copy(grid = newGrid)
                updatedRings = (updatedRings - physicsResult.collectedRings.size).coerceAtLeast(0)
                updatedScore += physicsResult.collectedRings.size * 500
                com.example.bounce2001recreation.ui.audio.SoundManager.playRing()
            }

            // 3. Level Exit -> Complete level only when all rings are collected
            val nextStatus = if (physicsResult.reachedExit && updatedRings == 0) {
                com.example.bounce2001recreation.ui.audio.SoundManager.playLevelComplete()
                GameStatus.LEVEL_COMPLETE
            } else {
                currentState.status
            }

            currentState.copy(
                status = nextStatus,
                exitLocked = physicsResult.reachedExit && updatedRings > 0,
                ball = physicsResult.updatedBall,
                currentLevel = updatedMap,
                ringsRemaining = updatedRings,
                score = updatedScore
            )
        }
    }
}
