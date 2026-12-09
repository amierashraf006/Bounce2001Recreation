
package com.example.bounce2001recreation.ui.menus

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
            fontFamily = FontFamily.Monospace
        )
    }
}

// ==========================================
// PAUSE IMAGE BUTTON
// ==========================================

@Composable
fun PauseImageButton(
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
            .alpha(
                if (isPressed.value) 0.5f else 1f
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentScale = ContentScale.Fit
    )
}

// ==========================================
// VOLUME SLIDER
// ==========================================

@Composable
fun VolumeSliderControl(
    modifier: Modifier = Modifier
) {

    val volume = SoundManager.volume

    Column(
        modifier = modifier
            .width(220.dp)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = if (volume == 0) {
                "SOUND: MUTED"
            } else {
                "SOUND VOLUME: $volume%"
            },
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Slider(
            value = volume.toFloat(),

            onValueChange = {
                SoundManager.updateVolume(it.toInt())
            },

            onValueChangeFinished = {
                SoundManager.playJump()
            },

            valueRange = 0f..100f,

            colors = SliderDefaults.colors(
                thumbColor = Color(0xFFFFD700),
                activeTrackColor = Color(0xFFFFD700),
                inactiveTrackColor = Color.Gray
            )
        )
    }
}
