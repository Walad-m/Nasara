package com.nasara.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nasara.app.domain.HabitId

/**
 * Procedural Kente Strip-Loom Accent Ribbon.
 * Abstracts traditional Ghanaian warp-and-weft blocks, Adwinasa diamonds, and Nkyinkyim rhythm
 * into a restrained, architectural luxury trim.
 */
@Composable
fun KenteWeaveRibbon(
    modifier: Modifier = Modifier,
    height: Dp = 5.dp,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val h = size.height
        val w = size.width
        // Base obsidian warp thread
        drawRect(color = NasaraPalette.InkTuntum, size = Size(w, h))

        val motifUnit = (h * 6.8f).coerceAtLeast(24f)
        var x = 0f
        var blockIndex = 0
        while (x < w) {
            val blockColor = when (blockIndex % 4) {
                0 -> NasaraPalette.GoldSika
                1 -> NasaraPalette.EmeraldAhaban
                2 -> NasaraPalette.InkTuntum
                else -> NasaraPalette.TerracottaKokoo
            }
            val blockWidth = motifUnit * 0.68f
            drawRect(
                color = blockColor,
                topLeft = Offset(x, 0f),
                size = Size(blockWidth, h),
            )

            // Horizontal warp threads weaving across the block
            val threadColor = if (blockIndex % 2 == 0) NasaraPalette.GoldLuminous else NasaraPalette.CanvasFitaa
            drawLine(
                color = threadColor.copy(alpha = 0.72f),
                start = Offset(x, h * 0.25f),
                end = Offset(x + blockWidth, h * 0.25f),
                strokeWidth = (h * 0.14f).coerceAtLeast(0.8f),
            )
            drawLine(
                color = threadColor.copy(alpha = 0.55f),
                start = Offset(x, h * 0.75f),
                end = Offset(x + blockWidth, h * 0.75f),
                strokeWidth = (h * 0.14f).coerceAtLeast(0.8f),
            )

            // Crisp Adwinasa center diamond between blocks
            val cx = x + blockWidth + (motifUnit - blockWidth) * 0.5f
            val r = h * 0.36f
            val diamond = Path().apply {
                moveTo(cx, h * 0.5f - r)
                lineTo(cx + r, h * 0.5f)
                lineTo(cx, h * 0.5f + r)
                lineTo(cx - r, h * 0.5f)
                close()
            }
            drawPath(diamond, color = NasaraPalette.GoldLuminous)

            x += motifUnit
            blockIndex++
        }
    }
}

/**
 * Interlocking Kente Handloom Progress Bar.
 * Cells weave sequentially left-to-right with warp stitch highlights instead of a generic flat line.
 */
@Composable
fun KenteLoomProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    segments: Int = 18,
    height: Dp = 10.dp,
    primaryColor: Color = NasaraPalette.EmeraldAhaban,
    accentColor: Color = NasaraPalette.GoldSika,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val gap = 3.dp.toPx()
        val totalGaps = (segments - 1) * gap
        val segWidth = ((size.width - totalGaps) / segments).coerceAtLeast(2f)
        val exactFilled = clamped * segments
        val radius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())

        for (i in 0 until segments) {
            val left = i * (segWidth + gap)
            val fillAmount = (exactFilled - i).coerceIn(0f, 1f)

            // Raw linen loom slot
            drawRoundRect(
                color = NasaraPalette.SurfaceLinen,
                topLeft = Offset(left, 0f),
                size = Size(segWidth, size.height),
                cornerRadius = radius,
            )

            if (fillAmount > 0.02f) {
                // Every 5th cell weaves in Honed Gold (Sika Futuro), others in primary Emerald
                val cellColor = if ((i + 1) % 5 == 0) accentColor else primaryColor
                val drawWidth = (segWidth * fillAmount).coerceAtLeast(2f)
                drawRoundRect(
                    color = cellColor,
                    topLeft = Offset(left, 0f),
                    size = Size(drawWidth, size.height),
                    cornerRadius = radius,
                )
                // Delicate woven weft stitch inside each filled cell
                if (fillAmount > 0.45f) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.28f),
                        start = Offset(left + 2f, size.height * 0.5f),
                        end = Offset(left + drawWidth - 2f, size.height * 0.5f),
                        strokeWidth = 1.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

/**
 * Tiny rotated Kente diamond marker (◆) used for active nav states and editorial flourishes.
 */
@Composable
fun KenteDiamond(
    modifier: Modifier = Modifier,
    color: Color = NasaraPalette.GoldSika,
    size: Dp = 7.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension / 2f
        val path = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r, cy)
            close()
        }
        drawPath(path, color = color)
    }
}

/**
 * Ultra-subtle 3% opacity woven warp-and-weft linen grid for sanctuary backgrounds.
 */
@Composable
fun KenteLinenBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val step = 18.dp.toPx()
        val lineColor = NasaraPalette.InkTuntum.copy(alpha = 0.028f)
        val goldDot = NasaraPalette.GoldSika.copy(alpha = 0.055f)
        var x = step
        while (x < size.width) {
            drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.8f)
            x += step
        }
        var y = step
        while (y < size.height) {
            drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.8f)
            y += step
        }
        // Subtle rhythmic Adwinasa cross points
        var gx = step * 2f
        while (gx < size.width) {
            var gy = step * 2f
            while (gy < size.height) {
                drawCircle(goldDot, radius = 1.3.dp.toPx(), center = Offset(gx, gy))
                gy += step * 3f
            }
            gx += step * 3f
        }
    }
}

/**
 * Signature gallery-white editorial card with warm porcelain border and optional Kente ribbon cap.
 */
@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    showKenteCap: Boolean = false,
    backgroundColor: Color = NasaraPalette.SurfacePure,
    borderColor: Color = NasaraPalette.BorderHairline,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .border(BorderStroke(1.dp, borderColor), shape),
        color = backgroundColor,
        shape = shape,
        shadowElevation = 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showKenteCap) {
                KenteWeaveRibbon(height = 4.dp)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content,
            )
        }
    }
}

enum class NasaraIconKind {
    WALK,
    TRANSIT,
    BOTTLE,
    RECYCLE,
    COOK,
    SOLAR,
    MEAL,
    LAUNDRY,
    CAMERA,
    DROPLET,
    FLAME,
    TREE,
    SPARKLE,
    SHIELD,
    TROPHY,
    SETTINGS,
    EXPORT,
    CHECK,
    LEAF,
}

fun HabitId.toIconKind(): NasaraIconKind = when (this) {
    HabitId.WALK_OR_CYCLE -> NasaraIconKind.WALK
    HabitId.PUBLIC_TRANSIT -> NasaraIconKind.TRANSIT
    HabitId.REUSABLE_BOTTLE -> NasaraIconKind.BOTTLE
    HabitId.SORTED_RECYCLING -> NasaraIconKind.RECYCLE
    HabitId.CLEAN_COOKING -> NasaraIconKind.COOK
    HabitId.SOLAR_OR_UNPLUG -> NasaraIconKind.SOLAR
    HabitId.PLANT_RICH_MEAL -> NasaraIconKind.MEAL
    HabitId.AIR_DRY_LAUNDRY -> NasaraIconKind.LAUNDRY
}

/**
 * Custom thin-stroke geometric iconography drawn cleanly on Compose Canvas.
 * Ensures razor-sharp consistency across Windows, macOS, Linux, and Android with zero OS emoji drift.
 */
@Composable
fun NasaraIcon(
    kind: NasaraIconKind,
    modifier: Modifier = Modifier,
    tint: Color = NasaraPalette.InkTuntum,
    size: Dp = 20.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(
            width = (w * 0.085f).coerceIn(1.3f, 2.4f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        when (kind) {
            NasaraIconKind.WALK -> {
                // Crisp bicycle / mobility wheels + frame
                val r = w * 0.19f
                drawCircle(tint, radius = r, center = Offset(w * 0.26f, h * 0.68f), style = stroke)
                drawCircle(tint, radius = r, center = Offset(w * 0.74f, h * 0.68f), style = stroke)
                val frame = Path().apply {
                    moveTo(w * 0.26f, h * 0.68f)
                    lineTo(w * 0.48f, h * 0.38f)
                    lineTo(w * 0.74f, h * 0.68f)
                    moveTo(w * 0.48f, h * 0.38f)
                    lineTo(w * 0.56f, h * 0.68f)
                    lineTo(w * 0.26f, h * 0.68f)
                    moveTo(w * 0.62f, h * 0.32f)
                    lineTo(w * 0.73f, h * 0.32f)
                    lineTo(w * 0.74f, h * 0.68f)
                }
                drawPath(frame, color = tint, style = stroke)
            }

            NasaraIconKind.TRANSIT -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.20f, h * 0.16f),
                    size = Size(w * 0.60f, h * 0.62f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), strokeWidth = stroke.width)
                drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.34f, h * 0.64f))
                drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.66f, h * 0.64f))
                drawLine(tint, Offset(w * 0.30f, h * 0.78f), Offset(w * 0.26f, h * 0.88f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.70f, h * 0.78f), Offset(w * 0.74f, h * 0.88f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }

            NasaraIconKind.BOTTLE -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.36f, h * 0.12f),
                    size = Size(w * 0.28f, h * 0.13f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                    style = stroke,
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.28f, h * 0.28f),
                    size = Size(w * 0.44f, h * 0.58f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.28f, h * 0.54f), Offset(w * 0.72f, h * 0.54f), strokeWidth = stroke.width)
            }

            NasaraIconKind.RECYCLE -> {
                val tri = Path().apply {
                    moveTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.82f, h * 0.74f)
                    lineTo(w * 0.18f, h * 0.74f)
                    close()
                }
                drawPath(tri, color = tint, style = stroke)
                drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.50f, h * 0.54f), style = stroke)
            }

            NasaraIconKind.COOK -> {
                val flame = Path().apply {
                    moveTo(w * 0.50f, h * 0.16f)
                    cubicTo(w * 0.74f, h * 0.42f, w * 0.74f, h * 0.66f, w * 0.50f, h * 0.72f)
                    cubicTo(w * 0.26f, h * 0.66f, w * 0.26f, h * 0.42f, w * 0.50f, h * 0.16f)
                }
                drawPath(flame, color = tint, style = stroke)
                drawLine(tint, Offset(w * 0.22f, h * 0.84f), Offset(w * 0.78f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }

            NasaraIconKind.SOLAR -> {
                drawCircle(tint, radius = w * 0.20f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                val rays = listOf(
                    Offset(0.50f, 0.12f) to Offset(0.50f, 0.22f),
                    Offset(0.50f, 0.78f) to Offset(0.50f, 0.88f),
                    Offset(0.12f, 0.50f) to Offset(0.22f, 0.50f),
                    Offset(0.78f, 0.50f) to Offset(0.88f, 0.50f),
                    Offset(0.23f, 0.23f) to Offset(0.30f, 0.30f),
                    Offset(0.70f, 0.70f) to Offset(0.77f, 0.77f),
                    Offset(0.77f, 0.23f) to Offset(0.70f, 0.30f),
                    Offset(0.30f, 0.70f) to Offset(0.23f, 0.77f),
                )
                rays.forEach { (a, b) ->
                    drawLine(tint, Offset(w * a.x, h * a.y), Offset(w * b.x, h * b.y), strokeWidth = stroke.width, cap = StrokeCap.Round)
                }
            }

            NasaraIconKind.MEAL -> {
                val bowl = Path().apply {
                    moveTo(w * 0.16f, h * 0.50f)
                    lineTo(w * 0.84f, h * 0.50f)
                    cubicTo(w * 0.82f, h * 0.78f, w * 0.68f, h * 0.84f, w * 0.50f, h * 0.84f)
                    cubicTo(w * 0.32f, h * 0.84f, w * 0.18f, h * 0.78f, w * 0.16f, h * 0.50f)
                }
                drawPath(bowl, color = tint, style = stroke)
                val sprout = Path().apply {
                    moveTo(w * 0.50f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.26f)
                    cubicTo(w * 0.50f, h * 0.18f, w * 0.66f, h * 0.18f, w * 0.68f, h * 0.30f)
                    cubicTo(w * 0.62f, h * 0.36f, w * 0.54f, h * 0.36f, w * 0.50f, h * 0.32f)
                }
                drawPath(sprout, color = tint, style = stroke)
            }

            NasaraIconKind.LAUNDRY -> {
                val wind1 = Path().apply {
                    moveTo(w * 0.16f, h * 0.36f)
                    lineTo(w * 0.66f, h * 0.36f)
                    cubicTo(w * 0.78f, h * 0.36f, w * 0.78f, h * 0.20f, w * 0.64f, h * 0.22f)
                }
                val wind2 = Path().apply {
                    moveTo(w * 0.16f, h * 0.56f)
                    lineTo(w * 0.78f, h * 0.56f)
                }
                val wind3 = Path().apply {
                    moveTo(w * 0.26f, h * 0.74f)
                    lineTo(w * 0.62f, h * 0.74f)
                    cubicTo(w * 0.72f, h * 0.74f, w * 0.72f, h * 0.86f, w * 0.60f, h * 0.85f)
                }
                drawPath(wind1, tint, style = stroke)
                drawPath(wind2, tint, style = stroke)
                drawPath(wind3, tint, style = stroke)
            }

            NasaraIconKind.CAMERA -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.14f, h * 0.28f),
                    size = Size(w * 0.72f, h * 0.54f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = stroke,
                )
                val topCap = Path().apply {
                    moveTo(w * 0.34f, h * 0.28f)
                    lineTo(w * 0.40f, h * 0.16f)
                    lineTo(w * 0.60f, h * 0.16f)
                    lineTo(w * 0.66f, h * 0.28f)
                }
                drawPath(topCap, tint, style = stroke)
                drawCircle(tint, radius = w * 0.15f, center = Offset(w * 0.50f, h * 0.55f), style = stroke)
            }

            NasaraIconKind.DROPLET -> {
                val drop = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    cubicTo(w * 0.78f, h * 0.48f, w * 0.80f, h * 0.78f, w * 0.50f, h * 0.86f)
                    cubicTo(w * 0.20f, h * 0.78f, w * 0.22f, h * 0.48f, w * 0.50f, h * 0.14f)
                }
                drawPath(drop, tint, style = stroke)
            }

            NasaraIconKind.FLAME -> {
                val path = Path().apply {
                    moveTo(w * 0.52f, h * 0.12f)
                    cubicTo(w * 0.80f, h * 0.40f, w * 0.82f, h * 0.76f, w * 0.50f, h * 0.88f)
                    cubicTo(w * 0.20f, h * 0.78f, w * 0.22f, h * 0.48f, w * 0.40f, h * 0.34f)
                    cubicTo(w * 0.40f, h * 0.48f, w * 0.48f, h * 0.48f, w * 0.52f, h * 0.12f)
                }
                drawPath(path, tint, style = stroke)
            }

            NasaraIconKind.TREE -> {
                drawCircle(tint, radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.40f), style = stroke)
                drawLine(tint, Offset(w * 0.50f, h * 0.48f), Offset(w * 0.50f, h * 0.86f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.32f, h * 0.86f), Offset(w * 0.68f, h * 0.86f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }

            NasaraIconKind.SPARKLE -> {
                val star = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    quadraticTo(w * 0.52f, h * 0.48f, w * 0.88f, h * 0.50f)
                    quadraticTo(w * 0.52f, h * 0.52f, w * 0.50f, h * 0.88f)
                    quadraticTo(w * 0.48f, h * 0.52f, w * 0.12f, h * 0.50f)
                    quadraticTo(w * 0.48f, h * 0.48f, w * 0.50f, h * 0.12f)
                }
                drawPath(star, tint, style = stroke)
            }

            NasaraIconKind.SHIELD -> {
                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    lineTo(w * 0.82f, h * 0.24f)
                    lineTo(w * 0.82f, h * 0.50f)
                    cubicTo(w * 0.82f, h * 0.72f, w * 0.64f, h * 0.84f, w * 0.50f, h * 0.88f)
                    cubicTo(w * 0.36f, h * 0.84f, w * 0.18f, h * 0.72f, w * 0.18f, h * 0.50f)
                    lineTo(w * 0.18f, h * 0.24f)
                    close()
                }
                drawPath(shield, tint, style = stroke)
                val check = Path().apply {
                    moveTo(w * 0.36f, h * 0.52f)
                    lineTo(w * 0.46f, h * 0.62f)
                    lineTo(w * 0.66f, h * 0.40f)
                }
                drawPath(check, tint, style = stroke)
            }

            NasaraIconKind.TROPHY -> {
                val cup = Path().apply {
                    moveTo(w * 0.26f, h * 0.18f)
                    lineTo(w * 0.74f, h * 0.18f)
                    lineTo(w * 0.68f, h * 0.52f)
                    cubicTo(w * 0.64f, h * 0.66f, w * 0.36f, h * 0.66f, w * 0.32f, h * 0.52f)
                    close()
                }
                drawPath(cup, tint, style = stroke)
                drawLine(tint, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.50f, h * 0.84f), strokeWidth = stroke.width)
                drawLine(tint, Offset(w * 0.32f, h * 0.84f), Offset(w * 0.68f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }

            NasaraIconKind.SETTINGS -> {
                drawCircle(tint, radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawCircle(tint, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
            }

            NasaraIconKind.EXPORT -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.66f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                val arrow = Path().apply {
                    moveTo(w * 0.34f, h * 0.34f)
                    lineTo(w * 0.50f, h * 0.18f)
                    lineTo(w * 0.66f, h * 0.34f)
                }
                drawPath(arrow, tint, style = stroke)
                val tray = Path().apply {
                    moveTo(w * 0.20f, h * 0.66f)
                    lineTo(w * 0.20f, h * 0.84f)
                    lineTo(w * 0.80f, h * 0.84f)
                    lineTo(w * 0.80f, h * 0.66f)
                }
                drawPath(tray, tint, style = stroke)
            }

            NasaraIconKind.CHECK -> {
                val check = Path().apply {
                    moveTo(w * 0.22f, h * 0.54f)
                    lineTo(w * 0.42f, h * 0.74f)
                    lineTo(w * 0.78f, h * 0.30f)
                }
                drawPath(check, tint, style = stroke)
            }

            NasaraIconKind.LEAF -> {
                val leaf = Path().apply {
                    moveTo(w * 0.20f, h * 0.80f)
                    cubicTo(w * 0.20f, h * 0.32f, w * 0.52f, h * 0.16f, w * 0.84f, h * 0.18f)
                    cubicTo(w * 0.82f, h * 0.54f, w * 0.62f, h * 0.82f, w * 0.20f, h * 0.80f)
                }
                drawPath(leaf, tint, style = stroke)
                drawLine(tint, Offset(w * 0.22f, h * 0.78f), Offset(w * 0.64f, h * 0.36f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
        }
    }
}
