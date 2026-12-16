
package com.example.bounce2001recreation.ui.menus

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bounce2001recreation.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun GameOverOverlay(
    score: Int,
    onRestart: () -> Unit
) {
    GameResultOverlay(
        score = score,
        titleRes = R.drawable.gameover,
        titleDescription = "GAME OVER",
        titleWidth = 384,
        titleHeight = 120,
        buttonText = "TRY AGAIN",
        buttonColor = Color(0xFFD32F2F),
        onButtonClick = onRestart
    )
}

@Composable
fun LevelCompleteOverlay(
    score: Int,
    isFinalLevel: Boolean = false,
    onNextLevel: () -> Unit
) {
    GameResultOverlay(
        score = score,
        titleRes = R.drawable.levelcomplete,
        titleDescription = "LEVEL COMPLETE!",
        titleWidth = 400,
        titleHeight = 125,
        buttonText = if (isFinalLevel) {
            "FINISH GAME"
        } else {
            "NEXT LEVEL"
        },
        buttonColor = Color(0xFF388E3C),
        onButtonClick = onNextLevel
    )
}
@Composable
private fun GameResultOverlay(
    score: Int,
    titleRes: Int,
    titleDescription: String,
    titleWidth: Int,
    titleHeight: Int,
    buttonText: String,
    buttonColor: Color,
    onButtonClick: () -> Unit
) {

    // Flash animation
    val titleAlpha = remember {
        mutableFloatStateOf(1f)
    }

    LaunchedEffect(Unit) {
        repeat(3) {

            titleAlpha.floatValue = 0f

            delay(250L.milliseconds)

            titleAlpha.floatValue = 1f

            delay(250L.milliseconds)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        // Result window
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

            // Result title
            Image(
                painter = painterResource(
                    id = titleRes
                ),
                contentDescription = titleDescription,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-60).dp)
                    .width(titleWidth.dp)
                    .height(titleHeight.dp)
                    .alpha(titleAlpha.floatValue),
                contentScale = ContentScale.Fit
            )

            // Final score
            Text(
                text = "FINAL SCORE: ${
                    score.toString().padStart(6, '0')
                }",
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 35.dp),
                color = Color(0xFF784A32),
                fontSize = 20.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold
            )

            // Action button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
            ) {
                MenuButton(
                    text = buttonText,
                    containerColor = buttonColor,
                    onClick = onButtonClick
                )
            }
        }
    }
}
