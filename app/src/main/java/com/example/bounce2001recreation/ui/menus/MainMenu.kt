
package com.example.bounce2001recreation.ui.menus

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.bounce2001recreation.R
import kotlin.math.roundToInt

@Composable
fun MainMenuScreen(
    onStartGame: () -> Unit
) {
    val titleScale = remember {
        Animatable(0.4f)
    }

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

        // Scrolling background
        MainMenuBackground()

        // Game title and Classic Edition
        MainMenuTitle(
            titleScale = titleScale.value
        )

        // Start button
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 140.dp)
        ) {
            MenuButton(
                text = "START GAME",
                containerColor = Color(0xFFD32F2F),
                onClick = onStartGame
            )
        }
    }
}

@Composable
private fun MainMenuBackground() {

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
                        x = -(
                                scrollProgress.value * screenWidth
                                ).roundToInt(),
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
                                (
                                        scrollProgress.value * screenWidth
                                        ).roundToInt(),
                        y = 0
                    )
                },
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun MainMenuTitle(
    titleScale: Float
) {

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // Main game title
        Image(
            painter = painterResource(
                id = R.drawable.title
            ),
            contentDescription = "BOUNCE 2001",
            modifier = Modifier
                .align(Alignment.Center)
                .width(544.dp)
                .height(170.dp)
                .scale(titleScale),
            contentScale = ContentScale.Fit
        )

        // Classic Edition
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
    }
}
