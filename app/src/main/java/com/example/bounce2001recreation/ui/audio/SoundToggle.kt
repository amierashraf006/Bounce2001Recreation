package com.example.bounce2001recreation.ui.audio

import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.sp

@Composable
fun SoundToggle() {

    var isMuted by remember {
        mutableStateOf(SoundManager.isMuted)
    }

    IconButton(
        onClick = {
            SoundManager.toggleMute()
            isMuted = SoundManager.isMuted
        }
    ) {
        Text(
            text = if (isMuted) "🔇" else "🔊",
            fontSize = 24.sp
        )
    }
}