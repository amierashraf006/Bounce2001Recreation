package com.example.bounce2001recreation

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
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
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            BounceGameCanvas(
                                gameState = gameState,
                                tileSize = gameViewModel.tileSize,
                                modifier = Modifier.fillMaxSize()
                            )

                            GameControls(
                                onLeftChanged = { gameViewModel.setMoveLeft(it) },
                                onRightChanged = { gameViewModel.setMoveRight(it) },
                                onJumpTriggered = { gameViewModel.triggerJump() },
                                modifier = Modifier.safeDrawingPadding()
                            )
                        }

                        GameHud(
                            gameState = gameState,
                            onPauseClicked = { gameViewModel.pauseGame() }
                        )
                    }
                    if (gameState.status == GameStatus.PLAYING) {
                        com.example.bounce2001recreation.ui.controls.ExitLockedWarning(
                            gameState = gameState,
                            modifier = Modifier.align(
                                androidx.compose.ui.Alignment.Center
                            )
                        )
                    }

                    // LAYER 2: Menu & Status Overlays
                    when (gameState.status) {
                        GameStatus.MAIN_MENU -> MainMenuScreen(
                            onStartGame = { gameViewModel.startGame() }
                        )

                        GameStatus.PAUSED -> PauseOverlay(
                            onResume = { gameViewModel.resumeGame() },
                            onRestart = { gameViewModel.restartLevel() }
                        )

                        GameStatus.GAME_OVER -> GameOverOverlay(
                            score = gameState.score,
                            onRestart = { gameViewModel.restartLevel() }
                        )

                        GameStatus.LEVEL_COMPLETE -> LevelCompleteOverlay(
                            score = gameState.score,
                            onNextLevel = { gameViewModel.restartLevel() }
                        )

                        GameStatus.PLAYING -> Unit
                    }
                }
            }
        }
    }
}