package com.example.bounce2001recreation.ui.controls

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.bounce2001recreation.R

@Composable
fun GameControls(
    onLeftChanged: (Boolean) -> Unit,
    onRightChanged: (Boolean) -> Unit,
    onJumpTriggered: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        val buttonSize = 37.dp

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Jump
            HoldableGameButton(
                rotation = 0f,
                buttonSize = buttonSize,
                description = "Jump",
                onPressStateChanged = { isPressed ->
                    if (isPressed) onJumpTriggered()
                }
            )

            // Left and Right
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HoldableGameButton(
                    rotation = -90f,
                    buttonSize = buttonSize,
                    description = "Left",
                    onPressStateChanged = onLeftChanged
                )

                HoldableGameButton(
                    rotation = 90f,
                    buttonSize = buttonSize,
                    description = "Right",
                    onPressStateChanged = onRightChanged
                )
            }
        }
    }
}

@Composable
private fun HoldableGameButton(
    rotation: Float,
    buttonSize: Dp,
    description: String,
    onPressStateChanged: (Boolean) -> Unit
) {
    var isPressed by remember {
        mutableStateOf(false)
    }

    val currentCallback by rememberUpdatedState(
        onPressStateChanged
    )

    Box(
        modifier = Modifier
            .size(buttonSize)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        currentCallback(true)

                        try {
                            tryAwaitRelease()
                        } finally {
                            isPressed = false
                            currentCallback(false)
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.arrowhead
            ),
            contentDescription = description,
            modifier = Modifier
                .fillMaxSize()
                .rotate(rotation)
                .alpha(if (isPressed) 0.5f else 1f),
            contentScale = ContentScale.Fit
        )
    }
}