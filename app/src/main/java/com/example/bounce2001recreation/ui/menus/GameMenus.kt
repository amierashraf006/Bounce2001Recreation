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
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.bounce2001recreation.R
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale

@Composable
fun MainMenuScreen(
    onStartGame: () -> Unit
) {

    val titleScale = remember { Animatable(0.4f) }

    LaunchedEffect(Unit) {
        titleScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.3f,
                stiffness = 150f
            )
        )
    }
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Background
        Image(
            painter = painterResource(
                id = R.drawable.greenforest_background
            ),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Title
        Image(
            painter = painterResource(
                id = R.drawable.title
            ),
            contentDescription = "BOUNCE 2001",
            modifier = Modifier
                .align(Alignment.Center)
                .width(544.dp)
                .height(170.dp)
                .scale(titleScale.value),
            contentScale = ContentScale.Fit
        )

        // Classic
        Image(
            painter = painterResource(
                id = R.drawable.classic
            ),
            contentDescription = "CLASSIC EDITION",
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-120).dp)
                .width(144.dp)
                .height(32.dp),
            contentScale = ContentScale.Fit
        )

        // Start button
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 140.dp)
        ) {
            RetroMenuButton(
                text = "START GAME",
                containerColor = Color(0xFFD32F2F),
                onClick = onStartGame
            )
        }
    }
}

@Composable
fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Pause window
        Box(
            modifier = Modifier
                .width(800.dp)
                .height(400.dp)
        ) {
            // Window background
            Image(
                painter = painterResource(
                    id = R.drawable.gamepaused
                ),
                contentDescription = "GAME PAUSED",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )

            // Buttons
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 90.dp),
                horizontalArrangement = Arrangement.spacedBy(50.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PauseImageButton(
                    imageRes = R.drawable.resume,
                    description = "RESUME",
                    onClick = onResume
                )

                PauseImageButton(
                    imageRes = R.drawable.restart,
                    description = "RESTART",
                    onClick = onRestart
                )
            }
        }
    }
}

@Composable
private fun PauseImageButton(
    imageRes: Int,
    description: String,
    onClick: () -> Unit
) {
    val interactionSource = remember {
        MutableInteractionSource()
    }

    val isPressed =
        interactionSource.collectIsPressedAsState()

    Image(
        painter = painterResource(id = imageRes),
        contentDescription = description,
        modifier = Modifier
            .width(102.dp)
            .height(34.dp)
            .alpha(if (isPressed.value) 0.5f else 1f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentScale = ContentScale.Fit
    )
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
