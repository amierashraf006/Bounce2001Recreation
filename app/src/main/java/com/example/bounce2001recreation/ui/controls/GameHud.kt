package com.example.bounce2001recreation.ui.controls

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.bounce2001recreation.data.models.GameState

@Composable
fun GameHud(
    gameState: GameState,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {

        // Tree bark background
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            repeat(9) {
                Image(
                    painter = painterResource(
                        id = R.drawable.treebark_tileset
                    ),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentScale = ContentScale.FillBounds
                )
            }
        }

        // HUD content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top +
                                WindowInsetsSides.End
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.6f)
                    .padding(
                        horizontal = 6.dp,
                        vertical = 10.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                // Lives
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        Image(
                            painter = painterResource(
                                id = R.drawable.life_tileset
                            ),
                            contentDescription = "Life",
                            modifier = Modifier
                                .weight(1f)
                                .height(24.dp)
                                .alpha(
                                    if (index < gameState.lives)
                                        1f else 0.2f
                                ),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                // Rings
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "RINGS:",
                        color = Color(0xFFFFD700),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )

                    Text(
                        text = gameState.ringsRemaining.toString(),
                        color = Color(0xFFFFD700),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                // Score
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "SCORE:",
                        color = Color(0xFFFFF4D6),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )

                    Text(
                        text = gameState.score.toString().padStart(6, '0'),
                        color = Color(0xFFFFF4D6),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

// Pause button
@Composable
fun GamePauseButton(
    onPauseClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(25.dp)
            .clickable { onPauseClicked() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.stop
            ),
            contentDescription = "Pause",
            modifier = Modifier.size(25.dp),
            contentScale = ContentScale.Fit
        )
    }
}