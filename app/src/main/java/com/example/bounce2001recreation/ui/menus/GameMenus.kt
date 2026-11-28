package com.example.bounce2001recreation.ui.menus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun MainMenuScreen(
    onStartGame: () -> Unit,
    onLevelSelect:() -> Unit
) {
    MenuOverlayContainer(
        title = "BOUNCE 2001",
        subtitle = "CLASSIC EDITION",
        backgroundColor = Color(0xFF121212),
        showBallEmblem = true
    ) {
        RetroMenuButton(
            text = "START GAME",
            containerColor = Color(0xFFD32F2F),
            onClick = onStartGame
        )
        Spacer(modifier = Modifier.height(12.dp))

        RetroMenuButton(
            text = "LEVEL SELECT",
            containerColor = Color(0xFF455A64),
            onClick = onLevelSelect
        )
    }
}

@Composable
fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit
) {
    MenuOverlayContainer(
        title = "GAME PAUSED",
        subtitle = "TAKE A BREATHER"
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            RetroMenuButton(
                text = "RESUME",
                containerColor = Color(0xFF388E3C),
                onClick = onResume
            )
            RetroMenuButton(
                text = "RESTART",
                containerColor = Color(0xFF455A64),
                onClick = onRestart
            )
        }
    }
}

@Composable
fun GameOverOverlay(
    score: Int,
    onRestart: () -> Unit
) {
    MenuOverlayContainer(
        title = "GAME OVER",
        titleColor = Color(0xFFEF5350),
        subtitle = "FINAL SCORE: ${score.toString().padStart(6, '0')}"
    ) {
        RetroMenuButton(
            text = "TRY AGAIN",
            containerColor = Color(0xFFD32F2F),
            onClick = onRestart
        )
    }
}

@Composable
fun LevelCompleteOverlay(
    score: Int,
    onNextLevel: () -> Unit
) {
    MenuOverlayContainer(
        title = "LEVEL COMPLETE!",
        titleColor = Color(0xFFFFD700),
        subtitle = "SCORE: ${score.toString().padStart(6, '0')}"
    ) {
        RetroMenuButton(
            text = "NEXT LEVEL",
            containerColor = Color(0xFF388E3C),
            onClick = onNextLevel
        )
    }
}

@Composable
private fun MenuOverlayContainer(
    title: String,
    subtitle: String? = null,
    titleColor: Color = Color.White,
    backgroundColor: Color = Color.Black.copy(alpha = 0.8f),
    showBallEmblem: Boolean = false,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .border(2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                .background(Color(0xFF1E1E1E), RoundedCornerShape(16.dp))
                .padding(horizontal = 40.dp, vertical = 28.dp)
        ) {
            if (showBallEmblem) {
                // Iconic Red Ball Logo
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFFD32F2F), shape = CircleShape)
                        .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = title,
                color = titleColor,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            if (subtitle != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFFFFD700),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            content()
        }
    }
}

@Composable
private fun RetroMenuButton(
    text: String,
    containerColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .width(180.dp)
            .height(48.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun LevelSelectScreen(
    highestUnlockedLevel: Int,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    MenuOverlayContainer(
        title = "LEVEL SELECT",
        subtitle = "CHOOSE YOUR LEVEL"
    ) {
        for (level in 1..3) {
            val unlocked = level <= highestUnlockedLevel

            Button(
                onClick = { onSelectLevel(level) },
                enabled = unlocked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF388E3C)
                ),
                modifier = Modifier.width(180.dp)
            ) {
                Text(
                    text = if (unlocked)
                        "LEVEL $level"
                    else
                        "LEVEL $level - LOCKED",
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        RetroMenuButton(
            text = "BACK",
            containerColor = Color(0xFF455A64),
            onClick = onBack
        )
    }
}
@Composable
fun MainMenuScreen(
    onStartGame: () -> Unit
) {
    val showLevelSelect =
        androidx.compose.runtime.saveable.rememberSaveable {
            androidx.compose.runtime.mutableStateOf(false)
        }

    if (showLevelSelect.value) {
        LevelSelectScreen(
            highestUnlockedLevel = 1,
            onSelectLevel = { level ->
                if (level == 1) {
                    showLevelSelect.value = false
                    onStartGame()
                }
            },
            onBack = {
                showLevelSelect.value = false
            }
        )
    } else {
        MainMenuScreen(
            onStartGame = onStartGame,
            onLevelSelect = {
                showLevelSelect.value = true
            }
        )
    }
}