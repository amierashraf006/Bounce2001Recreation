package com.example.bounce2001recreation.ui.menus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bounce2001recreation.ui.audio.SoundManager

// ==========================================
// REUSABLE MENU BUTTON
// ==========================================

@Composable
fun MenuButton(
    text: String,
    containerColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor
        ),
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
            fontFamily = FontFamily.Serif
        )
    }
}

private val PauseTextColor = Color(0xFF784A32)
private val PauseBorderColor = Color(0xFF603821)
private val PauseButtonColor = Color(0xFFFFEDBC)
private val PauseButtonFontFamily = FontFamily.Monospace

@Composable
fun PauseImageButton(
    imageRes: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PauseButton(onClick = onClick, modifier = modifier) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = description,
            modifier = Modifier.fillMaxSize(0.92f),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun PauseTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp
) {
    val shape = RoundedCornerShape(3.dp)
    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }

    PauseButton(
        onClick = onClick,
        modifier = modifier,
        decoration = Modifier
            .background(PauseButtonColor, shape)
            .border(1.dp, PauseBorderColor, shape)
    ) {
        BasicText(
            text = text,
            modifier = Modifier
                .padding(horizontal = 5.dp)
                .drawWithContent {
                    drawContent()
                    // Reinforce the weight even when the selected font has no Black face.
                    textLayout?.let { layout ->
                        drawText(
                            textLayoutResult = layout,
                            color = PauseTextColor,
                            drawStyle = Stroke(width = fontSize.toPx() * 0.045f, join = StrokeJoin.Round)
                        )
                    }
                },
            onTextLayout = { textLayout = it },
            style = TextStyle(
                color = PauseTextColor,
                fontSize = fontSize,
                fontFamily = PauseButtonFontFamily,
                fontWeight = FontWeight.Black
            ),
            autoSize = TextAutoSize.StepBased(minFontSize = 1.sp, maxFontSize = fontSize),
            softWrap = false,
            maxLines = 1
        )
    }
}

@Composable
private fun PauseButton(
    onClick: () -> Unit,
    modifier: Modifier,
    decoration: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .alpha(if (isPressed) 0.5f else 1f)
            .then(decoration),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolumeSliderControl(
    modifier: Modifier = Modifier.width(220.dp),
    labelFontSize: TextUnit = 12.sp,
    labelHeight: Dp = 16.dp,
    sliderHeight: Dp = 22.dp
) {
    val volume = SoundManager.volume
    val colors = SliderDefaults.colors(
        thumbColor = Color(0xFFFFD34F),
        activeTrackColor = PauseBorderColor,
        inactiveTrackColor = Color(0xFFCB9C74)
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.height(labelHeight),
            contentAlignment = Alignment.Center
        ) {
            BasicText(
                text = if (volume == 0) "SOUND: MUTED" else "SOUND VOLUME: $volume%",
                style = TextStyle(
                    color = PauseTextColor,
                    fontSize = labelFontSize,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                ),
                autoSize = TextAutoSize.StepBased(minFontSize = 1.sp, maxFontSize = labelFontSize),
                softWrap = false,
                maxLines = 1
            )
        }

        Slider(
            value = volume.toFloat(),
            onValueChange = { SoundManager.updateVolume(it.toInt()) },
            onValueChangeFinished = { SoundManager.playJump() },
            modifier = Modifier
                .fillMaxWidth()
                .height(sliderHeight)
                .semantics { contentDescription = "SOUND VOLUME" },
            valueRange = 0f..100f,
            colors = colors,
            thumb = {
                Box(
                    Modifier
                        .size(sliderHeight * 0.64f)
                        .background(colors.thumbColor, CircleShape)
                        .border(1.dp, PauseBorderColor, CircleShape)
                )
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    sliderState = sliderState,
                    modifier = Modifier.height(sliderHeight * 0.27f),
                    colors = colors,
                    thumbTrackGapSize = 0.dp,
                    drawStopIndicator = null
                )
            }
        )
    }
}
