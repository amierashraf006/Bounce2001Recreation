package com.example.bounce2001recreation.ui.menus

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.bounce2001recreation.R
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val LEVEL_PANEL_ASPECT = 1734f / 1054f
private const val STAMP_WIDTH_FRACTION = 0.455f

private data class StampPosition(val imageRes: Int, val left: Float, val top: Float)

private val levelStamps = listOf(
    StampPosition(R.drawable.level1, left = 0.062f, top = 0.094f),
    StampPosition(R.drawable.level2, left = 0.245f, top = 0.260f),
    StampPosition(R.drawable.level3, left = 0.472f, top = 0.400f)
)

@Composable
fun SelectLevelOverlay(
    playEntrance: Boolean,
    onLevelSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    val stampDrops = remember(playEntrance) {
        List(levelStamps.size) { Animatable(if (playEntrance) 0f else 1f) }
    }
    val backGrowth = remember(playEntrance) { Animatable(if (playEntrance) 0f else 1f) }
    LaunchedEffect(playEntrance) {
        if (playEntrance) {
            delay(150)
            for (stamp in stampDrops) {
                stamp.animateTo(0.7f, tween(130, easing = FastOutLinearInEasing))
                stamp.animateTo(1f, tween(105, easing = LinearOutSlowInEasing))
                delay(70)
            }
            backGrowth.animateTo(1f, tween(260, easing = LinearOutSlowInEasing))
        }
    }

    Dialog(
        onDismissRequest = onBack,
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val insets = WindowInsets.safeDrawing.asPaddingValues()
            val direction = LocalLayoutDirection.current
            val sideInset = maxOf(
                insets.calculateLeftPadding(direction),
                insets.calculateRightPadding(direction)
            )
            val verticalInset = maxOf(insets.calculateTopPadding(), insets.calculateBottomPadding())
            val safeWidth = maxWidth - (sideInset + 4.dp) * 2
            val safeHeight = maxHeight - (verticalInset + 4.dp) * 2
            val panelHeight = minOf(
                336.dp,
                maxHeight * 0.90f,
                maxWidth * 0.90f / LEVEL_PANEL_ASPECT,
                safeHeight,
                safeWidth / LEVEL_PANEL_ASPECT
            )
            if (panelHeight <= 0.dp) return@BoxWithConstraints

            val panelWidth = panelHeight * LEVEL_PANEL_ASPECT
            val stampWidth = panelWidth * STAMP_WIDTH_FRACTION
            val backHeight = panelHeight * 0.142f
            Box(Modifier.size(panelWidth, panelHeight)) {
                Image(
                    painter = painterResource(R.drawable.anotherbackground),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Fit
                )

                levelStamps.forEachIndexed { index, stamp ->
                    val level = index + 1
                    LevelStamp(
                        level = level,
                        imageRes = stamp.imageRes,
                        width = stampWidth,
                        dropProgress = stampDrops[index].value,
                        modifier = Modifier.absoluteOffset(
                            x = panelWidth * stamp.left,
                            y = panelHeight * stamp.top
                        ),
                        onClick = { onLevelSelected(level) }
                    )
                }

                val backProgress = backGrowth.value
                if (backProgress > 0f) {
                    LevelBackButton(
                        onClick = onBack,
                        enabled = backProgress == 1f,
                        height = backHeight,
                        modifier = Modifier
                            .absoluteOffset(x = panelWidth * 0.121f, y = panelHeight * 0.742f)
                            .size(width = panelWidth * 0.211f, height = backHeight)
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0.5f, 1f)
                                scaleX = lerp(0.72f, 1f, backProgress)
                                scaleY = backProgress
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelStamp(
    level: Int,
    imageRes: Int,
    width: Dp,
    dropProgress: Float,
    modifier: Modifier,
    onClick: () -> Unit
) {
    if (dropProgress == 0f) return

    val painter = painterResource(imageRes)
    val height = width * (painter.intrinsicSize.height / painter.intrinsicSize.width)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val approach = (dropProgress / 0.7f).coerceAtMost(1f)
    val stampScale = if (dropProgress < 0.7f) {
        lerp(1.25f, 0.94f, approach)
    } else {
        lerp(0.94f, 1f, (dropProgress - 0.7f) / 0.3f)
    }

    Box(
        modifier = modifier.size(width, height),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    // Erase specks from the ink layer so the parchment shows through.
                    compositingStrategy = CompositingStrategy.Offscreen
                    val inkOpacity = (approach * 2.4f).coerceAtMost(1f)
                    alpha = if (pressed) 0.64f else inkOpacity
                    scaleX = stampScale
                    scaleY = stampScale
                    translationY = -size.height * 0.10f * (1f - approach)
                }
                .stampWear(level),
            contentScale = ContentScale.Fit
        )

        Box(
            Modifier
                .size(width * 0.967f, width * 0.276f)
                .graphicsLayer { rotationZ = -14f }
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = dropProgress == 1f,
                    role = Role.Button,
                    onClick = onClick
                )
                .semantics { contentDescription = "LEVEL ${level}" }
        )
    }
}

private fun Modifier.stampWear(seed: Int): Modifier = drawWithCache {
    val random = Random(seed)
    val specks = Path()
    val scratches = Path()
    repeat(3000) { index ->
        val x = random.nextFloat() * size.width
        val y = random.nextFloat() * size.height
        val width = size.width * (0.0028f + random.nextFloat() * 0.0108f)
        val height = size.height * (0.0032f + random.nextFloat() * 0.010f)
        val path = if (index % 4 == 0) scratches else specks
        path.addRect(Rect(x, y, x + width, y + height))
    }
    onDrawWithContent {
        drawContent()
        drawPath(specks, Color.Black, alpha = 0.55f, blendMode = BlendMode.DstOut)
        drawPath(scratches, Color.Black, alpha = 0.87f, blendMode = BlendMode.DstOut)
    }
}

@Composable
private fun LevelBackButton(
    onClick: () -> Unit,
    enabled: Boolean,
    height: Dp,
    modifier: Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()


    val bevel = height * 0.14f
    val shape = RoundedCornerShape(height * 0.24f)
    val labelSize = (height.value * 0.46f).coerceAtLeast(1f).sp
    Box(
        modifier
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Box(
            Modifier
                .matchParentSize()
                .background(Color(0xFF691C19), shape)
                .border(1.dp, Color(0xFF4B2019), shape)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(
                    top = if (pressed) bevel else 0.dp,
                    bottom = if (pressed) 0.dp else bevel
                )
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xFFFF9877),
                        0.09f to Color(0xFFF0644D),
                        0.52f to Color(0xFFD1382C),
                        1f to Color(0xFFAD251F)
                    ),
                    shape
                )
                .border(1.dp, Color(0xFF76221C), shape),
            contentAlignment = Alignment.Center
        ) {
            BasicText(
                text = "BACK",
                modifier = Modifier.padding(horizontal = bevel),
                style = TextStyle(
                    color = Color(0xFFFFEDCB),
                    fontSize = labelSize,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif
                ),
                autoSize = TextAutoSize.StepBased(minFontSize = 1.sp, maxFontSize = labelSize),
                softWrap = false,
                maxLines = 1
            )
        }
    }
}
