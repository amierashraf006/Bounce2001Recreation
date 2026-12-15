package com.example.bounce2001recreation.ui.menus

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding

@Composable
fun SelectLevelOverlay(
    onLevelSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(800.dp)
                .height(400.dp)
                .background(Color.Yellow)
        )

        Column(
            modifier = Modifier
                .width(800.dp)
                .height(400.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            for (level in 1..3) {
                MenuButton(
                    text = "LEVEL $level",
                    containerColor = Color(0xFF388E3C),
                    onClick = { onLevelSelected(level) }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            MenuButton(
                text = "BACK",
                containerColor = Color(0xFF757575),
                onClick = onBack
            )
        }
    }
}