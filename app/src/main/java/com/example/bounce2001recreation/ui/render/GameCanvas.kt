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
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.grassdirt_flat_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val grassDirtFloatBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.grassdirt_float_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val grassDirtFloatLeftBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.grassdirt_floatleft_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val grassDirtFloatRightBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.grassdirt_floatright_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val grassDirtSlantedLeftBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.grassdirt_slantedleft_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val grassDirtSlantedRightBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.grassdirt_slantedright_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val treeBarkBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.treebark_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val dirtBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.dirt_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val coinBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.coin_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val spikeBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.spike_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val doorBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.door_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val gravityUpBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.gravityup_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val gravityDownBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.gravitydown_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val inflateBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.inflate_tileset)
        val scaled = original?.let { android.graphics.Bitmap.createScaledBitmap(it, tileSize.toInt(), tileSize.toInt(), true) }
        scaled?.asImageBitmap()
    }
    val deflateBitmap = remember(tileSize) {
        val original = BitmapFactory.decodeResource(context.resources, R.drawable.deflate_tileset)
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
            drawLevelGrid(
                levelMap,
                tileSize,
                grassDirtBitmap,
                grassDirtFloatBitmap,
                grassDirtFloatLeftBitmap,
                grassDirtFloatRightBitmap,
                grassDirtSlantedLeftBitmap,
                grassDirtSlantedRightBitmap,
                treeBarkBitmap,
                dirtBitmap,
                coinBitmap,
                spikeBitmap,
                doorBitmap,
                gravityUpBitmap,
                gravityDownBitmap,
                inflateBitmap,
                deflateBitmap
            )
            drawBall(gameState.ball)
            }
        }
    }
}

private fun DrawScope.drawLevelGrid(
    map: LevelMap,
    tileSize: Float,
    grassDirtBitmap: ImageBitmap?,
    grassDirtFloatBitmap: ImageBitmap?,
    grassDirtFloatLeftBitmap: ImageBitmap?,
    grassDirtFloatRightBitmap: ImageBitmap?,
    grassDirtSlantedLeftBitmap: ImageBitmap?,
    grassDirtSlantedRightBitmap: ImageBitmap?,
    treeBarkBitmap: ImageBitmap?,
    dirtBitmap: ImageBitmap?,
    coinBitmap: ImageBitmap?,
    spikeBitmap: ImageBitmap?,
    doorBitmap: ImageBitmap?,
    gravityUpBitmap: ImageBitmap?,
    gravityDownBitmap: ImageBitmap?,
    inflateBitmap: ImageBitmap?,
    deflateBitmap: ImageBitmap?
) {
    map.grid.forEachIndexed { rowIndex, row ->
        row.forEachIndexed { colIndex, tileType ->
            val left = colIndex * tileSize
            val top = rowIndex * tileSize
            val topLeft = Offset(left, top)
            val size = Size(tileSize, tileSize)

            when (tileType) {

                TileType.BRICK -> {
                    if (grassDirtBitmap != null) {
                        drawImage(
                            image = grassDirtBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    }
                }

                TileType.GRASSDIRT_FLOAT -> {
                    if (grassDirtFloatBitmap != null) {
                        drawImage(
                            image = grassDirtFloatBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    }
                }

                TileType.GRASSDIRT_FLOAT_LEFT -> {
                    if (grassDirtFloatLeftBitmap != null) {
                        drawImage(
                            image = grassDirtFloatLeftBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    }
                }

                TileType.GRASSDIRT_FLOAT_RIGHT -> {
                    if (grassDirtFloatRightBitmap != null) {
                        drawImage(
                            image = grassDirtFloatRightBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    }
                }

                TileType.GRASSDIRT_SLANTED_LEFT -> {
                    if (grassDirtSlantedLeftBitmap != null) {
                        drawImage(
                            image = grassDirtSlantedLeftBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    }
                }

                TileType.GRASSDIRT_SLANTED_RIGHT -> {
                    if (grassDirtSlantedRightBitmap != null) {
                        drawImage(
                            image = grassDirtSlantedRightBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    }
                }

                TileType.TREEBARK -> {
                    if (treeBarkBitmap != null) {
                        drawImage(
                            image = treeBarkBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    }
                }

                TileType.DIRT -> {
                    if (dirtBitmap != null) {
                        drawImage(
                            image = dirtBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    }
                }

                TileType.SPIKE -> {
                    if (spikeBitmap != null) {
                        drawImage(
                            image = spikeBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    } else {
                        // Sharp grey triangular spike pointing upward fallback
                        val spikePath = Path().apply {
                            moveTo(left + tileSize / 2f, top)
                            lineTo(left + tileSize, top + tileSize)
                            lineTo(left, top + tileSize)
                            close()
                        }
                        drawPath(path = spikePath, color = Color(0xFF424242))
                    }
                }

                TileType.WATER -> {
                    // Translucent blue water block
                    drawRect(color = Color(0x880288D1), topLeft = topLeft, size = size)
                }

                TileType.GOLD_RING -> {
                    if (coinBitmap != null) {
                        drawImage(
                            image = coinBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    } else {
                        // Vertical golden oval ring fallback
                        drawOval(
                            color = Color(0xFFFFD700),
                            topLeft = Offset(left + tileSize * 0.25f, top + tileSize * 0.1f),
                            size = Size(tileSize * 0.5f, tileSize * 0.8f),
                            style = Stroke(width = 6f)
                        )
                    }
                }

                TileType.LEVEL_EXIT -> {
                    if (doorBitmap != null) {
                        drawImage(
                            image = doorBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    } else {
                        // Dark archway door fallback
                        drawRect(color = Color(0xFF212121), topLeft = topLeft, size = size)
                    }
                }

                TileType.GRAVITY_UP -> {
                    if (gravityUpBitmap != null) {
                        drawImage(
                            image = gravityUpBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    } else {
                        drawRect(color = Color(0xFF7B1FA2), topLeft = topLeft, size = size)
                    }
                }

                TileType.GRAVITY_DOWN -> {
                    if (gravityDownBitmap != null) {
                        drawImage(
                            image = gravityDownBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    } else {
                        drawRect(color = Color(0xFF7B1FA2), topLeft = topLeft, size = size)
                    }
                }

                TileType.INFLATE_PUMP -> {
                    if (inflateBitmap != null) {
                        drawImage(
                            image = inflateBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    } else {
                        drawRect(color = Color(0xFF388E3C), topLeft = topLeft, size = size)
                    }
                }

                TileType.DEFLATE_PUMP -> {
                    if (deflateBitmap != null) {
                        drawImage(
                            image = deflateBitmap,
                            dstOffset = IntOffset(left.toInt(), top.toInt()),
                            dstSize = IntSize(tileSize.toInt(), tileSize.toInt())
                        )
                    } else {
                        drawRect(color = Color(0xFF388E3C), topLeft = topLeft, size = size)
                    }
                }

                TileType.EMPTY -> Unit // Draw nothing for airspace
            }
        }
    }
}

private fun DrawScope.drawBall(ball: BallState) {
    val center = Offset(ball.xX, ball.yY)
    val ballColor = if (ball.isSuperBall) Color(0xFF1565C0) else Color(0xFF2E7D32)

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
