package com.nasara.app.ui

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nasara.app.domain.BubblePopEffect
import com.nasara.app.domain.EnergyBubble
import com.nasara.app.domain.LiveAtmosphere
import com.nasara.app.domain.NasaraProfileState
import com.nasara.app.domain.ScientificCarbonEngine
import com.nasara.app.domain.TreeStage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The Living Tree Sanctuary — interactive botanical centerpiece of Nasara.
 * Features a procedural 5-stage African Acacia / Baobab artwork, ambient sunlight,
 * gently bobbing tappable Green Energy bubbles, Kente Loom growth bar, and watering ritual.
 */
@Composable
fun LivingTreeSanctuaryCard(
    profile: NasaraProfileState,
    atmosphere: LiveAtmosphere,
    lastPopEffect: BubblePopEffect?,
    wateredToday: Boolean,
    stageHeight: Dp,
    onCollectBubble: (String) -> Unit,
    onCollectAllBubbles: () -> Unit,
    onWaterOwnTree: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedGrowth by animateFloatAsState(
        targetValue = profile.treeGrowthFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "treeGrowth",
    )

    EditorialCard(
        modifier = modifier,
        showKenteCap = true,
        contentPadding = 16.dp,
    ) {
        // Sanctuary editorial top bar: stage label + ambient live sky pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                KenteDiamond(color = NasaraPalette.GoldSika, size = 7.dp)
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "STAGE ${profile.currentTreeStage.stageNumber} OF 5",
                    style = MaterialTheme.typography.labelSmall,
                    color = NasaraPalette.GoldSika,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            // Quiet ambient atmosphere pill (live Open-Meteo when online, graceful offline fallback)
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NasaraPalette.CanvasFitaa,
                border = BorderStroke(1.dp, NasaraPalette.BorderHairline),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    NasaraIcon(
                        kind = NasaraIconKind.SOLAR,
                        tint = NasaraPalette.GoldSika,
                        size = 12.dp,
                    )
                    Text(
                        text = "${atmosphere.conditionLabel} · ${atmosphere.temperatureC.roundToInt()}°C",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = NasaraPalette.InkSecondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = profile.currentTreeStage.title,
                style = MaterialTheme.typography.headlineSmall,
                color = NasaraPalette.InkTuntum,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${ScientificCarbonEngine.formatGramsCompact(profile.currentTreeGrams)} / 5.00 kg",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = NasaraPalette.EmeraldAhaban,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }

        Spacer(Modifier.height(12.dp))

        // Interactive Botanical Sanctuary Stage with Floating Green Energy Bubbles
        SanctuaryCanvasStage(
            treeStage = profile.currentTreeStage,
            growthFraction = animatedGrowth,
            bubbles = profile.floatingBubbles,
            lastPopEffect = lastPopEffect,
            onCollectBubble = onCollectBubble,
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight),
        )

        Spacer(Modifier.height(14.dp))

        // Handloom Kente Growth Bar
        KenteLoomProgressBar(
            progress = animatedGrowth,
            segments = 18,
            height = 10.dp,
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = profile.currentTreeStage.kenteWisdom,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = NasaraPalette.InkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${(profile.treeGrowthFraction * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = NasaraPalette.GoldSika,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }

        Spacer(Modifier.height(14.dp))

        // Clean 2-action ritual bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val bubbleCount = profile.floatingBubbles.size
            if (bubbleCount > 0) {
                Button(
                    onClick = onCollectAllBubbles,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NasaraPalette.EmeraldAhaban,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                ) {
                    NasaraIcon(kind = NasaraIconKind.SPARKLE, tint = NasaraPalette.GoldLuminous, size = 15.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (bubbleCount == 1) "Collect Energy (1)" else "Collect All ($bubbleCount)",
                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            OutlinedButton(
                onClick = onWaterOwnTree,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (wateredToday) NasaraPalette.BorderHairline else NasaraPalette.EmeraldBorder,
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (wateredToday) NasaraPalette.CanvasFitaa else NasaraPalette.EmeraldSoft,
                    contentColor = if (wateredToday) NasaraPalette.InkMuted else NasaraPalette.EmeraldAhaban,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            ) {
                NasaraIcon(
                    kind = if (wateredToday) NasaraIconKind.CHECK else NasaraIconKind.DROPLET,
                    tint = if (wateredToday) NasaraPalette.InkMuted else NasaraPalette.EmeraldAhaban,
                    size = 15.dp,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (wateredToday) "Watered Today" else "Water Tree +150g",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = if (wateredToday) NasaraPalette.InkMuted else NasaraPalette.EmeraldAhaban,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun SanctuaryCanvasStage(
    treeStage: TreeStage,
    growthFraction: Float,
    bubbles: List<EnergyBubble>,
    lastPopEffect: BubblePopEffect?,
    onCollectBubble: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "sanctuaryMotion")
    val breezeAngle by infinite.animateFloat(
        initialValue = -1.5f,
        targetValue = 1.5f,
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
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "haloRotation",
    )
    val bubbleFloat by infinite.animateFloat(
        initialValue = -4.5f,
        targetValue = 4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bubbleBob",
    )

    val popProgress = remember { Animatable(1f) }
    LaunchedEffect(lastPopEffect?.id) {
        if (lastPopEffect != null) {
            popProgress.snapTo(0f)
            popProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            )
        }
    }

    val stageShape = RoundedCornerShape(18.dp)
    BoxWithConstraints(
        modifier = modifier
            .clip(stageShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFDF8),
                        Color(0xFFFAF4E4),
                        Color(0xFFEFF6F0),
                    ),
                ),
            )
            .border(BorderStroke(1.dp, NasaraPalette.BorderHairline), stageShape),
    ) {
        val boxW = maxWidth
        val boxH = maxHeight

        // Subtle woven Kente linen backdrop
        KenteLinenBackdrop(modifier = Modifier.fillMaxSize())

        // Procedural Botanical African Acacia / Baobab Artwork
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val centerX = w * 0.50f
            val groundY = h * 0.83f

            // Soft golden sunlight radial halo behind the canopy
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NasaraPalette.GoldLuminous.copy(alpha = 0.22f),
                        NasaraPalette.GoldSoft.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(centerX, h * 0.40f),
                    radius = h * 0.44f,
                ),
                radius = h * 0.44f,
                center = Offset(centerX, h * 0.40f),
            )

            // Geometric Kente sun-ring astrolabe rotating gently behind the crown
            val sunRingRadius = minOf(w, h) * 0.34f
            drawCircle(
                color = NasaraPalette.GoldSika.copy(alpha = 0.16f),
                radius = sunRingRadius,
                center = Offset(centerX, h * 0.43f),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(
                color = NasaraPalette.EmeraldAhaban.copy(alpha = 0.10f),
                radius = sunRingRadius * 1.14f,
                center = Offset(centerX, h * 0.43f),
                style = Stroke(width = 0.8.dp.toPx()),
            )
            // 4 tiny rotating Adwinasa gold motes on the orbital ring
            for (k in 0 until 4) {
                val angleRad = ((haloPhase + k * 90f) * PI / 180.0)
                val mx = centerX + (cos(angleRad) * sunRingRadius).toFloat()
                val my = h * 0.43f + (sin(angleRad) * sunRingRadius).toFloat()
                drawCircle(
                    color = NasaraPalette.GoldSika.copy(alpha = 0.42f),
                    radius = 2.4.dp.toPx(),
                    center = Offset(mx, my),
                )
            }

            // Sculpted savanna earth mound & subtle topographic horizon curves
            val backHill = Path().apply {
                moveTo(0f, h)
                lineTo(0f, groundY + h * 0.04f)
                cubicTo(w * 0.25f, groundY - h * 0.06f, w * 0.72f, groundY - h * 0.05f, w, groundY + h * 0.03f)
                lineTo(w, h)
                close()
            }
            drawPath(
                path = backHill,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFDFEDE4), Color(0xFFEAE5D7)),
                    startY = groundY - h * 0.06f,
                    endY = h,
                ),
            )

            val frontMound = Path().apply {
                moveTo(0f, h)
                lineTo(0f, groundY + h * 0.08f)
                cubicTo(w * 0.30f, groundY - h * 0.01f, w * 0.70f, groundY - h * 0.01f, w, groundY + h * 0.08f)
                lineTo(w, h)
                close()
            }
            drawPath(
                path = frontMound,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFEFE9DB), Color(0xFFE3DAC7)),
                    startY = groundY,
                    endY = h,
                ),
            )

            // Soft contact shadow directly under trunk
            drawOval(
                color = NasaraPalette.InkTuntum.copy(alpha = 0.11f),
                topLeft = Offset(centerX - w * 0.14f, groundY - h * 0.01f),
                size = Size(w * 0.28f, h * 0.055f),
            )

            // Draw the evolving living tree with gentle breeze sway pivoted at the root
            rotate(degrees = breezeAngle, pivot = Offset(centerX, groundY)) {
                drawLivingBotanicalTree(
                    centerX = centerX,
                    groundY = groundY,
                    stageHeight = h,
                    stage = treeStage,
                    growthFraction = growthFraction,
                )
            }
        }

        // Interactive Floating Tappable Green Energy Bubbles!
        val bubbleDiameter = 78.dp
        bubbles.forEachIndexed { index, bubble ->
            val phaseSign = if (index % 2 == 0) 1f else -1f
            val bobY = bubbleFloat * phaseSign
            val safeX = bubble.xFraction.coerceIn(0.16f, 0.84f)
            val safeY = bubble.yFraction.coerceIn(0.18f, 0.56f)

            Box(
                modifier = Modifier
                    .offset(
                        x = (boxW * safeX) - (bubbleDiameter / 2),
                        y = (boxH * safeY) - (bubbleDiameter / 2) + bobY.dp,
                    )
                    .size(bubbleDiameter),
            ) {
                GreenEnergyBubbleOrb(
                    bubble = bubble,
                    onClick = { onCollectBubble(bubble.id) },
                )
            }
        }

        // Rising golden-emerald "+510g" pop feedback effect when a bubble is collected
        if (lastPopEffect != null && popProgress.value < 0.99f) {
            val t = popProgress.value
            val risePx = (-44f * t).roundToInt()
            val alpha = (1f - t).coerceIn(0f, 1f)
            val scale = 0.85f + 0.35f * t
            val safeX = lastPopEffect.xFraction.coerceIn(0.20f, 0.80f)
            val safeY = lastPopEffect.yFraction.coerceIn(0.18f, 0.55f)

            Surface(
                modifier = Modifier
                    .offset(x = (boxW * safeX) - 36.dp, y = (boxH * safeY) - 18.dp)
                    .offset { IntOffset(0, risePx) }
                    .scale(scale)
                    .alpha(alpha),
                shape = RoundedCornerShape(999.dp),
                color = NasaraPalette.GoldSoft,
                border = BorderStroke(1.dp, NasaraPalette.GoldSika),
            ) {
                Text(
                    text = lastPopEffect.label,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = NasaraPalette.EmeraldAhaban,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        // Gentle guidance whisper at bottom-center if bubbles are waiting vs empty
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
            shape = RoundedCornerShape(999.dp),
            color = Color.White.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, NasaraPalette.BorderHairline),
        ) {
            Text(
                text = if (bubbles.isNotEmpty()) {
                    "Tap any glowing bubble to nourish your tree"
                } else {
                    "Tap a 1-tap habit to grow fresh Green Energy"
                },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    color = NasaraPalette.InkSecondary,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun GreenEnergyBubbleOrb(
    bubble: EnergyBubble,
    onClick: () -> Unit,
) {
    val isGold = bubble.isPhotoVerified
    val rimColor = if (isGold) NasaraPalette.GoldSika else NasaraPalette.EmeraldVibrant
    val coreBg = if (isGold) Color(0xFFFFFAEB) else Color(0xFFEDF9F2)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color.White, coreBg),
                    radius = 90f,
                ),
            )
            .border(
                border = BorderStroke(if (isGold) 2.dp else 1.5.dp, rimColor),
                shape = CircleShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "+${ScientificCarbonEngine.formatGramsCompact(bubble.gramsCo2)}",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = FontFamily.Serif,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isGold) NasaraPalette.InkTuntum else NasaraPalette.EmeraldAhaban,
                ),
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = bubble.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    letterSpacing = 0.1.sp,
                    color = NasaraPalette.InkSecondary,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun DrawScope.drawLivingBotanicalTree(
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

    // Subtle live micro-growth scale so every tapped bubble visibly expands the tree!
    val scale = 0.86f + (growthFraction * 0.18f)
    val unit = stageHeight * 0.01f * scale

    when (stage) {
        TreeStage.SEEDLING -> {
            // Tender organic green stem + twin sunlit cotyledon leaves
            val stem = Path().apply {
                moveTo(centerX, groundY)
                cubicTo(centerX - unit * 2f, groundY - unit * 12f, centerX + unit * 2f, groundY - unit * 22f, centerX, groundY - unit * 29f)
            }
            drawPath(stem, color = midLeaf, style = Stroke(width = unit * 2.4f, cap = StrokeCap.Round))

            val leftLeaf = Path().apply {
                moveTo(centerX, groundY - unit * 22f)
                cubicTo(centerX - unit * 14f, groundY - unit * 34f, centerX - unit * 22f, groundY - unit * 22f, centerX - unit * 2f, groundY - unit * 18f)
            }
            drawPath(leftLeaf, color = brightLeaf)

            val rightLeaf = Path().apply {
                moveTo(centerX, groundY - unit * 26f)
                cubicTo(centerX + unit * 16f, groundY - unit * 42f, centerX + unit * 24f, groundY - unit * 26f, centerX + unit * 2f, groundY - unit * 21f)
            }
            drawPath(rightLeaf, color = sunLeaf)
        }

        TreeStage.YOUNG_ACACIA -> {
            // Slender sculptural sapling trunk + two graceful rising branches
            drawTaperedTrunk(centerX, groundY, trunkHeight = unit * 36f, baseHalfW = unit * 3.8f, topHalfW = unit * 1.8f, barkDark, barkWarm)
            drawBranch(centerX, groundY - unit * 24f, centerX - unit * 16f, groundY - unit * 38f, unit * 1.9f, barkDark)
            drawBranch(centerX, groundY - unit * 27f, centerX + unit * 17f, groundY - unit * 40f, unit * 1.8f, barkDark)

            drawFoliageCluster(centerX - unit * 16f, groundY - unit * 40f, unit * 13f, deepLeaf, midLeaf, brightLeaf)
            drawFoliageCluster(centerX + unit * 16f, groundY - unit * 42f, unit * 12.5f, deepLeaf, midLeaf, brightLeaf)
            drawFoliageCluster(centerX, groundY - unit * 48f, unit * 16f, midLeaf, brightLeaf, sunLeaf)
        }

        TreeStage.FLOURISHING_GROVE -> {
            drawTaperedTrunk(centerX, groundY, trunkHeight = unit * 42f, baseHalfW = unit * 5.2f, topHalfW = unit * 2.4f, barkDark, barkWarm)
            drawBranch(centerX, groundY - unit * 26f, centerX - unit * 24f, groundY - unit * 42f, unit * 2.4f, barkDark)
            drawBranch(centerX, groundY - unit * 30f, centerX + unit * 24f, groundY - unit * 44f, unit * 2.4f, barkDark)
            drawBranch(centerX, groundY - unit * 36f, centerX - unit * 10f, groundY - unit * 52f, unit * 1.8f, barkDark)

            drawFoliageCluster(centerX - unit * 24f, groundY - unit * 44f, unit * 15f, deepLeaf, midLeaf, brightLeaf)
            drawFoliageCluster(centerX + unit * 24f, groundY - unit * 45f, unit * 15f, deepLeaf, midLeaf, brightLeaf)
            drawFoliageCluster(centerX - unit * 11f, groundY - unit * 53f, unit * 16f, midLeaf, brightLeaf, sunLeaf)
            drawFoliageCluster(centerX + unit * 11f, groundY - unit * 52f, unit * 15.5f, midLeaf, brightLeaf, sunLeaf)
            drawFoliageCluster(centerX, groundY - unit * 58f, unit * 17f, midLeaf, brightLeaf, sunLeaf)
        }

        TreeStage.ROYAL_CANOPY, TreeStage.ANCIENT_BAOBAB -> {
            val isAncient = stage == TreeStage.ANCIENT_BAOBAB
            val baseHalf = if (isAncient) unit * 7.5f else unit * 6.2f
            val trunkH = if (isAncient) unit * 46f else unit * 44f

            drawTaperedTrunk(centerX, groundY, trunkHeight = trunkH, baseHalfW = baseHalf, topHalfW = unit * 3.0f, barkDark, barkWarm)
            drawBranch(centerX, groundY - unit * 28f, centerX - unit * 30f, groundY - unit * 44f, unit * 2.8f, barkDark)
            drawBranch(centerX, groundY - unit * 31f, centerX + unit * 30f, groundY - unit * 46f, unit * 2.8f, barkDark)
            drawBranch(centerX, groundY - unit * 37f, centerX - unit * 14f, groundY - unit * 56f, unit * 2.1f, barkDark)
            drawBranch(centerX, groundY - unit * 38f, centerX + unit * 14f, groundY - unit * 55f, unit * 2.1f, barkDark)

            // Broad majestic African acacia layered crown
            drawFoliageCluster(centerX - unit * 30f, groundY - unit * 47f, unit * 16f, deepLeaf, midLeaf, brightLeaf)
            drawFoliageCluster(centerX + unit * 30f, groundY - unit * 48f, unit * 16f, deepLeaf, midLeaf, brightLeaf)
            drawFoliageCluster(centerX - unit * 16f, groundY - unit * 55f, unit * 18f, deepLeaf, midLeaf, brightLeaf)
            drawFoliageCluster(centerX + unit * 16f, groundY - unit * 54f, unit * 18f, deepLeaf, midLeaf, brightLeaf)
            drawFoliageCluster(centerX, groundY - unit * 61f, unit * 21f, midLeaf, brightLeaf, sunLeaf)

            // Sika Futuro Gold blossoms celebrating Royal Canopy & Ready-to-Plant maturity!
            val blossoms = listOf(
                Offset(centerX - unit * 24f, groundY - unit * 48f),
                Offset(centerX - unit * 10f, groundY - unit * 60f),
                Offset(centerX + unit * 12f, groundY - unit * 58f),
                Offset(centerX + unit * 25f, groundY - unit * 49f),
                Offset(centerX, groundY - unit * 67f),
            )
            blossoms.forEachIndexed { idx, pt ->
                val r = if (isAncient) unit * 2.5f else unit * 1.9f
                drawCircle(color = blossomGold.copy(alpha = 0.35f), radius = r * 1.9f, center = pt)
                drawCircle(color = if (idx % 2 == 0) blossomGold else Color(0xFFFFE59B), radius = r, center = pt)
            }
        }
    }
}

private fun DrawScope.drawTaperedTrunk(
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

private fun DrawScope.drawBranch(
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

private fun DrawScope.drawFoliageCluster(
    cx: Float,
    cy: Float,
    radius: Float,
    shadowColor: Color,
    mainColor: Color,
    highlightColor: Color,
) {
    // Wide oval silhouette inspired by iconic flat-topped African Acacia canopies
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
