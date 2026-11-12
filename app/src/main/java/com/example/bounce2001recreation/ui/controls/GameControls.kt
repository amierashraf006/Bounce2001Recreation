package com.example.bounce2001recreation.ui.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameControls(
    onLeftChanged: (Boolean) -> Unit,
    onRightChanged: (Boolean) -> Unit,
    onJumpTriggered: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Bottom-Left: Directional Movement (Left & Right)
        Row(
            modifier = Modifier.align(Alignment.BottomStart),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HoldableGameButton(
                label = "◀",
                onPressStateChanged = onLeftChanged
            )
            HoldableGameButton(
                label = "▶",
                onPressStateChanged = onRightChanged
            )
        }

        // Bottom-Right: Jump Action Button
        HoldableGameButton(
            label = "▲",
            isCircle = true,
            modifier = Modifier.align(Alignment.BottomEnd),
            onPressStateChanged = { isPressed ->
                if (isPressed) onJumpTriggered()
            }
        )
    }
}

@Composable
private fun HoldableGameButton(
    modifier: Modifier = Modifier,
    label: String,
    isCircle: Boolean = false,
    onPressStateChanged: (Boolean) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val shape = if (isCircle) CircleShape else RoundedCornerShape(16.dp)
    val bgColor = if (isPressed) Color.White.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.2f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(72.dp)
            .clip(shape)
            .background(bgColor)
            .border(2.dp, Color.White.copy(alpha = 0.6f), shape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        onPressStateChanged(true)
                        tryAwaitRelease()
                        isPressed = false
                        onPressStateChanged(false)
                    }
                )
            }
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
