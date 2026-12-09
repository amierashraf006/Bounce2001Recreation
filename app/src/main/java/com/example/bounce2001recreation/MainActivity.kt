package com.example.bounce2001recreation

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import com.example.bounce2001recreation.data.models.GameStatus
import com.example.bounce2001recreation.ui.controls.GameControls
import com.example.bounce2001recreation.ui.controls.GameHud
import com.example.bounce2001recreation.ui.loop.GameViewModel
import com.example.bounce2001recreation.ui.menus.GameOverOverlay
import com.example.bounce2001recreation.ui.menus.LevelCompleteOverlay
import com.example.bounce2001recreation.ui.menus.MainMenuScreen
import com.example.bounce2001recreation.ui.menus.PauseOverlay
import com.example.bounce2001recreation.ui.render.BounceGameCanvas
import com.example.bounce2001recreation.ui.theme.Bounce2001RecreationTheme
import kotlinx.coroutines.isActive
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import com.example.bounce2001recreation.ui.controls.GamePauseButton
import com.example.bounce2001recreation.ui.audio.SoundManager
import com.example.bounce2001recreation.data.repository.LevelProvider
class MainActivity : ComponentActivity() {

    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        enableEdgeToEdge()

        setContent {
            Bounce2001RecreationTheme {
                val gameState by gameViewModel.gameState.collectAsState()

                LaunchedEffect(Unit) {
                    var lastFrameNanos = withFrameNanos { it }
                    while (isActive) {
                        withFrameNanos { currentFrameNanos ->
                            val deltaTime = ((currentFrameNanos - lastFrameNanos) / 1_000_000_000f)
                                .coerceAtMost(0.05f)
                            lastFrameNanos = currentFrameNanos
                            gameViewModel.onFrameTick(deltaTime)
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    // LAYER 1: Active Gameplay (Canvas + Touch Controls + HUD at bottom)

                    val hudRatio = 0.11f

                    val columns =
                        (gameState.currentLevel?.widthInTiles ?: 15)
                            .coerceAtLeast(2)

                    val canvasRatio =
                        (1f - hudRatio) * columns / (columns - 1f)

                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Game area
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxWidth(canvasRatio)
                                .fillMaxHeight()
                                .clipToBounds()
                        ) {
                            BounceGameCanvas(
                                gameState = gameState,
                                tileSize = gameViewModel.tileSize,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Pause button
                            GamePauseButton(
                                onPauseClicked = {
                                    gameViewModel.pauseGame()
                                },
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .offset(x = 15.dp, y = 25.dp)
                            )
                        }

                        // Right side HUD
                        GameHud(
                            gameState = gameState,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxWidth(hudRatio)
                                .fillMaxHeight()
                        )
                    }

                    // Right side controls
                    if (gameState.status != GameStatus.MAIN_MENU) {
                        GameControls(
                            onLeftChanged = {
                                gameViewModel.setMoveLeft(it)
                            },
                            onRightChanged = {
                                gameViewModel.setMoveRight(it)
                            },
                            onJumpTriggered = {
                                gameViewModel.triggerJump()
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .fillMaxWidth(0.25f)
                                .fillMaxHeight(0.45f)
                                .offset(x = 65.dp, y = 0.dp)
                        )
                    }

                    // LAYER 2: Menu & Status Overlays
                    when (gameState.status) {

                        GameStatus.MAIN_MENU -> MainMenuScreen(
                            onStartGame = {
                                gameViewModel.startGame()
                            }
                        )

                        GameStatus.PAUSED -> PauseOverlay(
                            onResume = {
                                gameViewModel.resumeGame()
                            },
                            onRestart = {
                                gameViewModel.restartLevel()
                            }
                        )

                        GameStatus.GAME_OVER -> GameOverOverlay(
                            score = gameState.score,
                            onRestart = {
                                gameViewModel.startGame()
                            }
                        )

                        GameStatus.LEVEL_COMPLETE -> LevelCompleteOverlay(
                            score = gameState.score,
                            isFinalLevel = (
                                    gameState.currentLevel?.id ==
                                            LevelProvider.TOTAL_LEVELS
                                    ),
                            onNextLevel = {
                                gameViewModel.advanceToNextLevel()
                            }
                        )

                        GameStatus.PLAYING -> Unit
                    }
                }
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        SoundManager.release()
    }
}
