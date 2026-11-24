package com.example.bounce2001recreation.ui.render

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.bounce2001recreation.R
import com.example.bounce2001recreation.data.models.BallState
import com.example.bounce2001recreation.data.models.GameState
import com.example.bounce2001recreation.data.models.LevelMap
import com.example.bounce2001recreation.data.models.TileType

@Composable
fun BounceGameCanvas(
    modifier: Modifier = Modifier,
    gameState: GameState,
    tileSize: Float = 64f

) {
    val context = LocalContext.current
    val grassDirtBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.grassdirt_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val treeBarkBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.treebark_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.greenforest_background),
            contentDescription = "Forest Background",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = 1.1f,
                    scaleY = 1.1f
                ),
            contentScale = ContentScale.Crop
        )

    Canvas(
        modifier = modifier
            .fillMaxSize()
    ) {
        val levelMap = gameState.currentLevel ?: return@Canvas

        // Calculate independent horizontal and vertical stretch factors
        val levelPixelWidth = levelMap.widthInTiles * tileSize
        val levelPixelHeight = levelMap.heightInTiles * tileSize

        val scaleX = if (levelPixelWidth > 0f) size.width / levelPixelWidth else 1f
        val scaleY = if (levelPixelHeight > 0f) size.height / levelPixelHeight else 1f

        scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset.Zero) {
            drawLevelGrid(levelMap, tileSize, grassDirtBitmap, treeBarkBitmap)
            drawBall(gameState.ball)
            }
        }
    }
}

private fun DrawScope.drawLevelGrid(
    map: LevelMap,
    tileSize: Float,
    grassDirtBitmap: ImageBitmap?,
    treeBarkBitmap: ImageBitmap?
) {
    map.grid.forEachIndexed { rowIndex, row ->
        row.forEachIndexed { colIndex, tileType ->
            val left = colIndex * tileSize
            val top = rowIndex * tileSize
            val topLeft = Offset(left, top)
            val size = Size(tileSize, tileSize)

            when (tileType) {
                TileType.BRICK -> {
                    val bitmapToDraw = if ((colIndex == 0 || colIndex == map.widthInTiles - 1) && treeBarkBitmap != null) {
                        treeBarkBitmap
                    } else {
                        grassDirtBitmap
                    }
                    if (bitmapToDraw != null) {
                        drawImage(
                            image = bitmapToDraw,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    }
                }

                TileType.SPIKE -> {
                    // Sharp grey triangular spike pointing upward
                    val spikePath = Path().apply {
                        moveTo(left + tileSize / 2f, top)
                        lineTo(left + tileSize, top + tileSize)
                        lineTo(left, top + tileSize)
                        close()
                    }
                    drawPath(path = spikePath, color = Color(0xFF424242))
                }

                TileType.WATER -> {
                    // Translucent blue water block
                    drawRect(color = Color(0x880288D1), topLeft = topLeft, size = size)
                }

                TileType.GOLD_RING -> {
                    // Vertical golden oval ring
                    drawOval(
                        color = Color(0xFFFFD700),
                        topLeft = Offset(left + tileSize * 0.25f, top + tileSize * 0.1f),
                        size = Size(tileSize * 0.5f, tileSize * 0.8f),
                        style = Stroke(width = 6f)
                    )
                }

                TileType.LEVEL_EXIT -> {
                    // Dark archway door
                    drawRect(color = Color(0xFF212121), topLeft = topLeft, size = size)
                }

                TileType.GRAVITY_UP, TileType.GRAVITY_DOWN -> {
                    // Purple gravity hoop
                    drawRect(
                        color = Color(0xFF7B1FA2),
                        topLeft = Offset(left + tileSize * 0.35f, top),
                        size = Size(tileSize * 0.3f, tileSize)
                    )
                }

                TileType.INFLATE_PUMP, TileType.DEFLATE_PUMP -> {
                    // Green pump pad
                    drawRect(
                        color = Color(0xFF388E3C),
                        topLeft = Offset(left, top + tileSize * 0.6f),
                        size = Size(tileSize, tileSize * 0.4f)
                    )
                }

                TileType.EMPTY -> Unit // Draw nothing for airspace
            }
        }
    }
}

private fun DrawScope.drawBall(ball: BallState) {
    val center = Offset(ball.xX, ball.yY)
    val ballColor = if (ball.isSuperBall) Color(0xFF1565C0) else Color(0xFFD32F2F)

    // Main ball body
    drawCircle(
        color = ballColor,
        radius = ball.radius,
        center = center
    )

    // Subtle white shine highlight for a 3D retro look
    drawCircle(
        color = Color.White.copy(alpha = 0.5f),
        radius = ball.radius * 0.28f,
        center = Offset(
            x = ball.xX - ball.radius * 0.3f,
            y = ball.yY - ball.radius * 0.3f
        )
    )
}
