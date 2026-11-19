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
            status = GameStatus.PLAYING,
            ball = startBall,
            currentLevel = debugMap,
            ringsRemaining = ringCount
        )
    }

    fun setMoveLeft(active: Boolean) {
        isMovingLeft = active
    }

    fun setMoveRight(active: Boolean) {
        isMovingRight = active
    }

    fun triggerJump() {
        jumpRequested = true
    }

    // Called every frame by LaunchedEffect in MainActivity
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
            currentState.copy(ball = physicsResult.updatedBall)
        }
    }
}
