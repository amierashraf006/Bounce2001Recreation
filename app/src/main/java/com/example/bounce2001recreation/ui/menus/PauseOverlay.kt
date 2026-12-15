
package com.example.bounce2001recreation.ui.menus

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.bounce2001recreation.R
import androidx.compose.material3.Button
import androidx.compose.material3.Text

@Composable
fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSelectLevel: () -> Unit,
    onBackToMainMenu: () -> Unit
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

            // Buttons and volume slider
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 90.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(50.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                // Resume button
                PauseImageButton(
                    imageRes = R.drawable.resume,
                    description = "RESUME",
                    onClick = onResume
                )

                // Restart button
                PauseImageButton(
                    imageRes = R.drawable.restart,
                    description = "RESTART",
                    onClick = onRestart
                )

                // Select level button
                Button(
                    onClick = onSelectLevel
                ) {
                    Text("SELECT LEVEL")
                }

                // Volume slider
                VolumeSliderControl()

                // Back to main menu button
                Button(
                    onClick = onBackToMainMenu
                ) {
                    Text("BACK TO MAIN MENU")
                }
            }
        }
    }
}
