package com.nasara.app.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.nasara.app.domain.TreeStage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Calm, editorial botanical living-tree artwork used on the Home score hero.
 * Grows organically across 5 African Acacia / Baobab stages as your recorded CO2 rises.
 */
@Composable
fun LivingTreeArtwork(
    stage: TreeStage,
    growthFraction: Float,
    modifier: Modifier = Modifier,
) {
    val animatedGrowth by animateFloatAsState(
        targetValue = growthFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "homeTreeGrowth",
    )

    val infinite = rememberInfiniteTransition(label = "treeSway")
    val breezeAngle by infinite.animateFloat(
        initialValue = -1.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breeze",
    )
    val haloPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "halo",
    )

    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFDF8),
                        Color(0xFFFAF4E4),
                        Color(0xFFEFF6F0),
                    ),
                ),
            )
            .border(BorderStroke(1.dp, NasaraPalette.BorderHairline), shape),
    ) {
        KenteLinenBackdrop(modifier = Modifier.fillMaxSize())

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.50f
            val groundY = h * 0.84f

            // Soft golden sunlight glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NasaraPalette.GoldLuminous.copy(alpha = 0.22f),
                        NasaraPalette.GoldSoft.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, h * 0.42f),
                    radius = h * 0.44f,
                ),
                radius = h * 0.44f,
                center = Offset(cx, h * 0.42f),
            )

            // Subtle Kente sun-ring astrolabe
            val sunR = minOf(w, h) * 0.34f
            drawCircle(
                color = NasaraPalette.GoldSika.copy(alpha = 0.16f),
                radius = sunR,
                center = Offset(cx, h * 0.44f),
                style = Stroke(width = 1.dp.toPx()),
            )
            for (k in 0 until 4) {
                val rad = ((haloPhase + k * 90f) * PI / 180.0)
                val mx = cx + (cos(rad) * sunR).toFloat()
                val my = h * 0.44f + (sin(rad) * sunR).toFloat()
                drawCircle(
                    color = NasaraPalette.GoldSika.copy(alpha = 0.40f),
                    radius = 2.dp.toPx(),
                    center = Offset(mx, my),
                )
            }

            // Sculpted savanna earth hill
            val mound = Path().apply {
                moveTo(0f, h)
                lineTo(0f, groundY + h * 0.06f)
                cubicTo(w * 0.28f, groundY - h * 0.04f, w * 0.72f, groundY - h * 0.04f, w, groundY + h * 0.06f)
                lineTo(w, h)
                close()
            }
            drawPath(
                path = mound,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE5EFE7), Color(0xFFE9E2D1)),
                    startY = groundY - h * 0.04f,
                    endY = h,
                ),
            )

            // Contact shadow
            drawOval(
                color = NasaraPalette.InkTuntum.copy(alpha = 0.10f),
                topLeft = Offset(cx - w * 0.14f, groundY - h * 0.01f),
                size = Size(w * 0.28f, h * 0.055f),
            )

            rotate(degrees = breezeAngle, pivot = Offset(cx, groundY)) {
                drawBotanicalTree(cx, groundY, h, stage, animatedGrowth)
            }
        }
    }
}

private fun DrawScope.drawBotanicalTree(
    centerX: Float,
    groundY: Float,
    stageHeight: Float,
    stage: TreeStage,
    growthFraction: Float,
) {
    val barkDark = Color(0xFF4A3528)
    val barkWarm = Color(0xFF6B4D3A)
    val deepLeaf = Color(0xFF0A5537)
    val midLeaf = Color(0xFF127A50)
    val brightLeaf = Color(0xFF219E6A)
    val sunLeaf = Color(0xFF56C28E)
    val blossomGold = NasaraPalette.GoldLuminous

    val scale = 0.86f + (growthFraction * 0.16f)
    val u = stageHeight * 0.01f * scale

    when (stage) {
        TreeStage.SEEDLING -> {
            val stem = Path().apply {
                moveTo(centerX, groundY)
                cubicTo(centerX - u * 2f, groundY - u * 12f, centerX + u * 2f, groundY - u * 22f, centerX, groundY - u * 29f)
            }
            drawPath(stem, color = midLeaf, style = Stroke(width = u * 2.5f, cap = StrokeCap.Round))
            val leftLeaf = Path().apply {
                moveTo(centerX, groundY - u * 22f)
                cubicTo(centerX - u * 14f, groundY - u * 34f, centerX - u * 22f, groundY - u * 22f, centerX - u * 2f, groundY - u * 18f)
            }
            drawPath(leftLeaf, color = brightLeaf)
            val rightLeaf = Path().apply {
                moveTo(centerX, groundY - u * 26f)
                cubicTo(centerX + u * 16f, groundY - u * 42f, centerX + u * 24f, groundY - u * 26f, centerX + u * 2f, groundY - u * 21f)
            }
            drawPath(rightLeaf, color = sunLeaf)
        }

        TreeStage.YOUNG_ACACIA -> {
            drawTrunk(centerX, groundY, u * 36f, u * 3.8f, u * 1.8f, barkDark, barkWarm)
            drawLimb(centerX, groundY - u * 24f, centerX - u * 16f, groundY - u * 38f, u * 1.9f, barkDark)
            drawLimb(centerX, groundY - u * 27f, centerX + u * 17f, groundY - u * 40f, u * 1.8f, barkDark)
            drawCrown(centerX - u * 16f, groundY - u * 40f, u * 13f, deepLeaf, midLeaf, brightLeaf)
            drawCrown(centerX + u * 16f, groundY - u * 42f, u * 12.5f, deepLeaf, midLeaf, brightLeaf)
            drawCrown(centerX, groundY - u * 48f, u * 16f, midLeaf, brightLeaf, sunLeaf)
        }

        TreeStage.FLOURISHING_GROVE -> {
            drawTrunk(centerX, groundY, u * 42f, u * 5.2f, u * 2.4f, barkDark, barkWarm)
            drawLimb(centerX, groundY - u * 26f, centerX - u * 24f, groundY - u * 42f, u * 2.4f, barkDark)
            drawLimb(centerX, groundY - u * 30f, centerX + u * 24f, groundY - u * 44f, u * 2.4f, barkDark)
            drawLimb(centerX, groundY - u * 36f, centerX - u * 10f, groundY - u * 52f, u * 1.8f, barkDark)
            drawCrown(centerX - u * 24f, groundY - u * 44f, u * 15f, deepLeaf, midLeaf, brightLeaf)
            drawCrown(centerX + u * 24f, groundY - u * 45f, u * 15f, deepLeaf, midLeaf, brightLeaf)
            drawCrown(centerX - u * 11f, groundY - u * 53f, u * 16f, midLeaf, brightLeaf, sunLeaf)
            drawCrown(centerX + u * 11f, groundY - u * 52f, u * 15.5f, midLeaf, brightLeaf, sunLeaf)
            drawCrown(centerX, groundY - u * 58f, u * 17f, midLeaf, brightLeaf, sunLeaf)
        }

        TreeStage.ROYAL_CANOPY, TreeStage.ANCIENT_BAOBAB -> {
            val isAncient = stage == TreeStage.ANCIENT_BAOBAB
            drawTrunk(centerX, groundY, if (isAncient) u * 46f else u * 44f, if (isAncient) u * 7.2f else u * 6.0f, u * 2.9f, barkDark, barkWarm)
            drawLimb(centerX, groundY - u * 28f, centerX - u * 28f, groundY - u * 44f, u * 2.7f, barkDark)
            drawLimb(centerX, groundY - u * 31f, centerX + u * 28f, groundY - u * 46f, u * 2.7f, barkDark)
            drawLimb(centerX, groundY - u * 37f, centerX - u * 13f, groundY - u * 55f, u * 2.0f, barkDark)
            drawLimb(centerX, groundY - u * 38f, centerX + u * 13f, groundY - u * 54f, u * 2.0f, barkDark)
            drawCrown(centerX - u * 28f, groundY - u * 47f, u * 15.5f, deepLeaf, midLeaf, brightLeaf)
            drawCrown(centerX + u * 28f, groundY - u * 48f, u * 15.5f, deepLeaf, midLeaf, brightLeaf)
            drawCrown(centerX - u * 15f, groundY - u * 55f, u * 17.5f, deepLeaf, midLeaf, brightLeaf)
            drawCrown(centerX + u * 15f, groundY - u * 54f, u * 17.5f, deepLeaf, midLeaf, brightLeaf)
            drawCrown(centerX, groundY - u * 60f, u * 20f, midLeaf, brightLeaf, sunLeaf)
            val blossoms = listOf(
                Offset(centerX - u * 22f, groundY - u * 48f),
                Offset(centerX - u * 9f, groundY - u * 60f),
                Offset(centerX + u * 11f, groundY - u * 58f),
                Offset(centerX + u * 23f, groundY - u * 49f),
                Offset(centerX, groundY - u * 66f),
            )
            blossoms.forEachIndexed { idx, pt ->
                val r = if (isAncient) u * 2.4f else u * 1.9f
                drawCircle(blossomGold.copy(alpha = 0.34f), radius = r * 1.9f, center = pt)
                drawCircle(if (idx % 2 == 0) blossomGold else Color(0xFFFFE59B), radius = r, center = pt)
            }
        }
    }
}

private fun DrawScope.drawTrunk(
    centerX: Float,
    groundY: Float,
    trunkHeight: Float,
    baseHalfW: Float,
    topHalfW: Float,
    barkDark: Color,
    barkWarm: Color,
) {
    val trunkPath = Path().apply {
        moveTo(centerX - baseHalfW, groundY + 2f)
        cubicTo(
            centerX - baseHalfW * 0.72f,
            groundY - trunkHeight * 0.35f,
            centerX - topHalfW * 1.15f,
            groundY - trunkHeight * 0.72f,
            centerX - topHalfW,
            groundY - trunkHeight,
        )
        lineTo(centerX + topHalfW, groundY - trunkHeight)
        cubicTo(
            centerX + topHalfW * 1.15f,
            groundY - trunkHeight * 0.72f,
            centerX + baseHalfW * 0.72f,
            groundY - trunkHeight * 0.35f,
            centerX + baseHalfW,
            groundY + 2f,
        )
        close()
    }
    drawPath(
        path = trunkPath,
        brush = Brush.horizontalGradient(
            colors = listOf(barkDark, barkWarm, barkDark),
            startX = centerX - baseHalfW,
            endX = centerX + baseHalfW,
        ),
    )
}

private fun DrawScope.drawLimb(
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float,
    thickness: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(x1, y1)
        quadraticTo((x1 + x2) * 0.5f, y1 - (y1 - y2) * 0.25f, x2, y2)
    }
    drawPath(path, color = color, style = Stroke(width = thickness, cap = StrokeCap.Round))
}

private fun DrawScope.drawCrown(
    cx: Float,
    cy: Float,
    radius: Float,
    shadowColor: Color,
    mainColor: Color,
    highlightColor: Color,
) {
    drawOval(
        color = shadowColor,
        topLeft = Offset(cx - radius * 1.18f, cy - radius * 0.62f),
        size = Size(radius * 2.36f, radius * 1.38f),
    )
    drawOval(
        color = mainColor,
        topLeft = Offset(cx - radius * 1.06f, cy - radius * 0.78f),
        size = Size(radius * 2.12f, radius * 1.24f),
    )
    drawOval(
        color = highlightColor.copy(alpha = 0.72f),
        topLeft = Offset(cx - radius * 0.72f, cy - radius * 0.80f),
        size = Size(radius * 1.35f, radius * 0.70f),
    )
}
