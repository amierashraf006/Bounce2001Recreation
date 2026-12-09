package com.example.bounce2001recreation.ui.menus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import com.example.bounce2001recreation.ui.audio.SoundManager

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

        // Scrolling Background
        val infiniteTransition = rememberInfiniteTransition()

        val scrollProgress = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 20000,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            val screenWidth = constraints.maxWidth

            // Background 1
            Image(
                painter = painterResource(
                    id = R.drawable.greenforest_background
                ),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .offset {
                        IntOffset(
                            x = -(scrollProgress.value * screenWidth).roundToInt(),
                            y = 0
                        )
                    },
                contentScale = ContentScale.Crop
            )

            // Background 2
            Image(
                painter = painterResource(
                    id = R.drawable.greenforest_background
                ),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .offset {
                        IntOffset(
                            x = screenWidth -
                                    (scrollProgress.value * screenWidth).roundToInt(),
                            y = 0
                        )
                    },
                contentScale = ContentScale.Crop
            )
        }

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
                VolumeSliderControl()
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
fun VolumeSliderControl(modifier: Modifier = Modifier) {
    val volume = SoundManager.volume
    Column(
        modifier = modifier.width(220.dp).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (volume == 0) "SOUND: MUTED" else "SOUND VOLUME: $volume%",
            color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold
        )
        Slider(
            value = volume.toFloat(),
            onValueChange = { SoundManager.updateVolume(it.toInt()) },
            onValueChangeFinished = { SoundManager.playJump() },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFFFFD700),
                activeTrackColor = Color(0xFFFFD700),
                inactiveTrackColor = Color.Gray
            )
        )
    }
}

@Composable
fun GameOverOverlay(
    score: Int,
    onRestart: () -> Unit
) {
    // Flash animation
    val titleAlpha = remember { mutableStateOf(1f) }

    LaunchedEffect(Unit) {
        repeat(3) {
            titleAlpha.value = 0f
            delay(250L)
            titleAlpha.value = 1f
            delay(250L)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Game over window
        Box(
            modifier = Modifier
                .width(560.dp)
                .height(280.dp)
        ) {
            // Window background
            Image(
                painter = painterResource(
                    id = R.drawable.background
                ),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )

            // Game over title
            Image(
                painter = painterResource(
                    id = R.drawable.gameover
                ),
                contentDescription = "GAME OVER",
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-60).dp)
                    .width(384.dp)
                    .height(120.dp)
                    .alpha(titleAlpha.value),
                contentScale = ContentScale.Fit
            )

            // Score
            Text(
                text = "FINAL SCORE: ${score.toString().padStart(6, '0')}",
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 35.dp),
                color = Color(0xFF784A32),
                fontSize = 20.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold
            )

            // Try again button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
            ) {
                RetroMenuButton(
                    text = "TRY AGAIN",
                    containerColor = Color(0xFFD32F2F),
                    onClick = onRestart
                )
            }
        }
    }
}

@Composable
fun LevelCompleteOverlay(
    score: Int,
    onNextLevel: () -> Unit
) {
    // Flash animation
    val titleAlpha = remember { mutableStateOf(1f) }

    LaunchedEffect(Unit) {
        repeat(3) {
            titleAlpha.value = 0f
            delay(250L)
            titleAlpha.value = 1f
            delay(250L)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Level Complete window
        Box(
            modifier = Modifier
                .width(560.dp)
                .height(280.dp)
        ) {
            // Window background
            Image(
                painter = painterResource(
                    id = R.drawable.background
                ),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )

            // Level Complete title
            Image(
                painter = painterResource(
                    id = R.drawable.levelcomplete
                ),
                contentDescription = "LEVEL COMPLETE!",
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-60).dp)
                    .width(400.dp)
                    .height(125.dp)
                    .alpha(titleAlpha.value),
                contentScale = ContentScale.Fit
            )

            // Score
            Text(
                text = "FINAL SCORE: ${score.toString().padStart(6, '0')}",
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 35.dp),
                color = Color(0xFF784A32),
                fontSize = 20.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold
            )

            // Next level button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
            ) {
                RetroMenuButton(
                    text = "NEXT LEVEL",
                    containerColor = Color(0xFF388E3C),
                    onClick = onNextLevel
                )
            }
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
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}
