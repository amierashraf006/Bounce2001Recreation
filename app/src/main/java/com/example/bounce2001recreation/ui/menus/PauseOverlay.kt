package com.example.bounce2001recreation.ui.menus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bounce2001recreation.R
import kotlin.math.roundToInt

// Visible parchment bounds in the original gamepaused.png (1296 x 1080).
private const val PAUSE_ART_LEFT = 33
private const val PAUSE_ART_TOP = 192
private const val PAUSE_ART_WIDTH = 1216
private const val PAUSE_ART_HEIGHT = 720
private const val PAUSE_ART_ASPECT = PAUSE_ART_WIDTH.toFloat() / PAUSE_ART_HEIGHT

@Composable
fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSelectLevel: () -> Unit,
    onBackToMainMenu: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val maxWindowHeight = 336.dp
        val safeInsets = WindowInsets.safeDrawing.asPaddingValues()
        val layoutDirection = LocalLayoutDirection.current
        val horizontalInset = maxOf(
            safeInsets.calculateLeftPadding(layoutDirection),
            safeInsets.calculateRightPadding(layoutDirection)
        )
        val verticalInset = maxOf(
            safeInsets.calculateTopPadding(),
            safeInsets.calculateBottomPadding()
        )
        val safeWidth = (maxWidth - (horizontalInset + 4.dp) * 2).coerceAtLeast(0.dp)
        val safeHeight = (maxHeight - (verticalInset + 4.dp) * 2).coerceAtLeast(0.dp)
        val windowHeight = minOf(
            maxWindowHeight,
            maxHeight * 0.90f,
            maxWidth * 0.90f / PAUSE_ART_ASPECT,
            safeHeight,
            safeWidth / PAUSE_ART_ASPECT
        )
        if (windowHeight <= 0.dp) return@BoxWithConstraints
        val scale = windowHeight / maxWindowHeight
        val imageButtonWidth = 150.dp * scale
        val textButtonWidth = 180.dp * scale
        val imageRowLift = 8.dp * scale
        val buttonHeight = 32.dp * scale
        val buttonGap = 14.dp * scale
        val sectionGap = 6.dp * scale
        val buttonFontSize = (16f * scale).coerceAtLeast(1f).sp
        val volumeFontSize = (12f * scale).coerceAtLeast(1f).sp
        val volumeWidth = 230.dp * scale

        // Position the controls below the subtitle baked into the artwork.
        val controlsTop = windowHeight * 0.595f
        val controlsHeight = windowHeight * 0.35f

        Box(Modifier.size(width = windowHeight * PAUSE_ART_ASPECT, height = windowHeight)) {
            PauseArtwork(Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = controlsTop)
                    .height(controlsHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(sectionGap, Alignment.CenterVertically)
            ) {
                Row(
                    modifier = Modifier.offset(y = -imageRowLift),
                    horizontalArrangement = Arrangement.spacedBy(buttonGap)
                ) {
                    PauseImageButton(
                        imageRes = R.drawable.resume,
                        description = "RESUME",
                        onClick = onResume,
                        modifier = Modifier.size(imageButtonWidth, buttonHeight)
                    )
                    PauseImageButton(
                        imageRes = R.drawable.restart,
                        description = "RESTART",
                        onClick = onRestart,
                        modifier = Modifier.size(imageButtonWidth, buttonHeight)
                    )
                }

                VolumeSliderControl(
                    modifier = Modifier.width(volumeWidth),
                    labelFontSize = volumeFontSize,
                    labelHeight = 16.dp * scale,
                    sliderHeight = 22.dp * scale
                )

                Row(horizontalArrangement = Arrangement.spacedBy(buttonGap)) {
                    PauseTextButton(
                        text = "SELECT LEVEL",
                        onClick = onSelectLevel,
                        modifier = Modifier.size(textButtonWidth, buttonHeight),
                        fontSize = buttonFontSize
                    )
                    PauseTextButton(
                        text = "BACK TO MAIN MENU",
                        onClick = onBackToMainMenu,
                        modifier = Modifier.size(textButtonWidth, buttonHeight),
                        fontSize = buttonFontSize
                    )
                }
            }
        }
    }
}

@Composable
private fun PauseArtwork(modifier: Modifier) {
    val artwork = ImageBitmap.imageResource(R.drawable.gamepaused)
    val scaleX = artwork.width / 1296f
    val scaleY = artwork.height / 1080f
    val visibleOffset = IntOffset(
        (PAUSE_ART_LEFT * scaleX).roundToInt(),
        (PAUSE_ART_TOP * scaleY).roundToInt()
    )
    val visibleSize = IntSize(
        (PAUSE_ART_WIDTH * scaleX).roundToInt(),
        (PAUSE_ART_HEIGHT * scaleY).roundToInt()
    )

    Canvas(modifier.semantics {
        contentDescription = "GAME PAUSED, TAKE A BREATHER"
        heading()
    }) {
        drawImage(
            image = artwork,
            srcOffset = visibleOffset,
            srcSize = visibleSize,
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
            filterQuality = FilterQuality.Medium
        )
    }
}
