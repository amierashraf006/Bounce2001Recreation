package com.example.bounce2001recreation.ui.controls

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.example.bounce2001recreation.R
import com.example.bounce2001recreation.data.models.GameState

@Composable
fun GameHud(
    gameState: GameState,
    onPauseClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1B1B1B))
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
        // Left Side: Remaining Lives
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(gameState.lives.coerceAtLeast(0)) {
                Image(
                    painter = painterResource(id = R.drawable.life_tileset),
                    contentDescription = "Life",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
            GameStatusIndicators(gameState)
        // Center: Remaining Gold Rings
        Text(
            text = "RINGS: ${gameState.ringsRemaining}",
            color = Color(0xFFFFD700),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        // Right Side: Score + Pause Button
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SCORE: ${gameState.score.toString().padStart(6, '0')}",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            com.example.bounce2001recreation.ui.audio.SoundToggle()

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.15f))
                    .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .clickable { onPauseClicked() }
            ) {
                Text(
                    text = "||",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
      }
    }
}@Composable
fun GameStatusIndicators(gameState: GameState) {

    androidx.compose.foundation.layout.Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "LVL " + (
                    gameState.currentLevel?.id
                        ?.toString()?.padStart(2, '0') ?: "--"
                    ),
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        if (gameState.ball.isSuperBall) {
            Text(
                text = "SUPER BALL",
                color = Color(0xFF69F0AE),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (gameState.ball.isGravityInverted) {
            Text(
                text = "GRAVITY ↑",
                color = Color(0xFF80DEEA),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
@Composable
fun ExitLockedWarning(
    gameState: GameState,
    modifier: Modifier = Modifier
) {
    val showWarning = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(false)
    }

    androidx.compose.runtime.LaunchedEffect(gameState.exitLocked) {
        if (gameState.exitLocked) {
            showWarning.value = true
        }
    }

    androidx.compose.runtime.LaunchedEffect(showWarning.value) {
        if (showWarning.value) {
            kotlinx.coroutines.delay(1500)
            showWarning.value = false
        }
    }

    if (showWarning.value) {
        Text(
            text = "COLLECT ALL RINGS FIRST!",
            color = Color(0xFFFFD700),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = modifier
                .background(
                    Color.Black.copy(alpha = 0.85f),
                    RoundedCornerShape(8.dp)
                )
                .padding(16.dp)
        )
    }
}
