package com.frostmind

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

enum class CrystalType {
    DEFAULT, SHARP, WIDE, TALL, GOLDEN, REFLECTING_BLUE,
    PINK_SPIKE, EMERALD_BLOCK, FADE_TWIST,
    LEGENDARY_AURORA, LEGENDARY_HEART, LEGENDARY_STAR
}

@Composable
fun CrystalComponent(
    modifier: Modifier = Modifier,
    growthProgress: Float = 1f,
    showPlatform: Boolean = true,
    type: CrystalType = CrystalType.DEFAULT,
    heroNormalized: Boolean = false
) {
    val progress = growthProgress.coerceIn(0f, 1f)
    val transition = rememberInfiniteTransition(label = "crystalAnimation")

    val pulse by transition.animateFloat(
        initialValue = 0.955f,
        targetValue = 1.070f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crystalPulse"
    )

    val shine by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "crystalShine"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val palette = paletteFor(type)
            val spec = specFor(type)
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val bottom = if (showPlatform) h * 0.78f else h * 0.84f
            val growthScale = 0.34f + progress * 0.68f
            val normalizedScale = if (heroNormalized) heroScaleFor(type) else 1f

            if (showPlatform) {
                drawCrystalPlatform(cx, bottom, w, h, palette)
            }

            drawCrystalHalo(cx, bottom, w, h, palette, progress)
            drawBaseAura(cx, bottom, w, h, palette, progress)

            withTransform({
                scale(growthScale * pulse * normalizedScale, growthScale * pulse * normalizedScale, pivot = Offset(cx, bottom))
            }) {
                drawCrystalCluster(cx, bottom, w, h, palette, spec)
                drawCrystalGlints(cx, bottom, w, h, palette, shine)
            }
        }
    }
}

private data class CrystalPalette(
    val darkest: Color,
    val dark: Color,
    val mid: Color,
    val light: Color,
    val ice: Color,
    val glow: Color,
    val accent: Color = Color.White
)

private data class CrystalSpec(
    val height: Float,
    val width: Float,
    val leftShardHeight: Float,
    val rightShardHeight: Float,
    val sideSpread: Float,
    val extraShards: Boolean,
    val bluntTop: Float
)

private fun paletteFor(type: CrystalType): CrystalPalette = when (type) {
    CrystalType.DEFAULT -> CrystalPalette(Color(0xFF071A38), Color(0xFF1457B8), Color(0xFF44B6FF), Color(0xFFA6EBFF), Color(0xFFF3FDFF), Color(0xFF32E4FF))
    CrystalType.SHARP -> CrystalPalette(Color(0xFF052130), Color(0xFF0C83A2), Color(0xFF35EAFF), Color(0xFFB3FAFF), Color(0xFFF7FFFF), Color(0xFF55EEFF))
    CrystalType.WIDE -> CrystalPalette(Color(0xFF072A39), Color(0xFF0C7185), Color(0xFF39D0D8), Color(0xFFAFF3F4), Color(0xFFF5FFFF), Color(0xFF36D6E2))
    CrystalType.TALL -> CrystalPalette(Color(0xFF121A50), Color(0xFF3251C8), Color(0xFF6995FF), Color(0xFFBADCFF), Color(0xFFF7FBFF), Color(0xFF7194FF))
    CrystalType.GOLDEN -> CrystalPalette(Color(0xFF442900), Color(0xFFB87708), Color(0xFFFFCA43), Color(0xFFFFEA98), Color(0xFFFFFFE2), Color(0xFFFFD055), Color(0xFFFFF0B8))
    CrystalType.REFLECTING_BLUE -> CrystalPalette(Color(0xFF091C46), Color(0xFF0D5CBF), Color(0xFF34B2FF), Color(0xFFB0ECFF), Color(0xFFF8FFFF), Color(0xFF49C6FF))
    CrystalType.PINK_SPIKE -> CrystalPalette(Color(0xFF5A0F3C), Color(0xFFB72077), Color(0xFFFF63A8), Color(0xFFFFB8DB), Color(0xFFFFF5FA), Color(0xFFFF73BB), Color(0xFFFFD2E7))
    CrystalType.EMERALD_BLOCK -> CrystalPalette(Color(0xFF083A23), Color(0xFF169054), Color(0xFF39E88C), Color(0xFFA9FFD0), Color(0xFFF3FFF8), Color(0xFF55F09E), Color(0xFFD8FFEA))
    CrystalType.FADE_TWIST -> CrystalPalette(Color(0xFF2B1050), Color(0xFF7333C8), Color(0xFFB461FF), Color(0xFFE2B6FF), Color(0xFFFCF5FF), Color(0xFFB56EFF), Color(0xFFECD4FF))
    CrystalType.LEGENDARY_AURORA -> CrystalPalette(Color(0xFF033043), Color(0xFF008C8B), Color(0xFF19F5D7), Color(0xFFA8FFF3), Color(0xFFF4FFFD), Color(0xFF00FFD8), Color(0xFFFFFFE6))
    CrystalType.LEGENDARY_HEART -> CrystalPalette(Color(0xFF56112A), Color(0xFFC02255), Color(0xFFFF6685), Color(0xFFFFB7C5), Color(0xFFFFF4F6), Color(0xFFFF4E78), Color(0xFFFFD8DE))
    CrystalType.LEGENDARY_STAR -> CrystalPalette(Color(0xFF473500), Color(0xFFB99008), Color(0xFFFFE146), Color(0xFFFFF6A4), Color(0xFFFFFDED), Color(0xFFFFDC30), Color(0xFFFFF8CD))
}

private fun specFor(type: CrystalType): CrystalSpec = when (type) {
    CrystalType.SHARP -> CrystalSpec(0.78f, 0.38f, 0.58f, 0.54f, 0.62f, false, 0.05f)
    CrystalType.WIDE -> CrystalSpec(0.66f, 0.56f, 0.48f, 0.46f, 0.70f, true, 0.18f)
    CrystalType.TALL -> CrystalSpec(0.84f, 0.34f, 0.60f, 0.58f, 0.56f, false, 0.04f)
    CrystalType.GOLDEN -> CrystalSpec(0.72f, 0.44f, 0.52f, 0.50f, 0.60f, false, 0.13f)
    CrystalType.REFLECTING_BLUE -> CrystalSpec(0.75f, 0.46f, 0.58f, 0.56f, 0.68f, true, 0.09f)
    CrystalType.PINK_SPIKE -> CrystalSpec(0.82f, 0.36f, 0.60f, 0.58f, 0.54f, false, 0.03f)
    CrystalType.EMERALD_BLOCK -> CrystalSpec(0.68f, 0.48f, 0.48f, 0.48f, 0.60f, false, 0.19f)
    CrystalType.FADE_TWIST -> CrystalSpec(0.74f, 0.42f, 0.56f, 0.54f, 0.66f, true, 0.10f)
    CrystalType.LEGENDARY_AURORA -> CrystalSpec(0.80f, 0.48f, 0.64f, 0.62f, 0.82f, true, 0.06f)
    CrystalType.LEGENDARY_HEART -> CrystalSpec(0.72f, 0.50f, 0.56f, 0.56f, 0.76f, true, 0.14f)
    CrystalType.LEGENDARY_STAR -> CrystalSpec(0.74f, 0.50f, 0.58f, 0.58f, 0.82f, true, 0.10f)
    else -> CrystalSpec(0.74f, 0.43f, 0.55f, 0.53f, 0.64f, true, 0.10f)
}

private fun heroScaleFor(type: CrystalType): Float = when (type) {
    CrystalType.DEFAULT -> 1.00f
    CrystalType.SHARP -> 1.05f
    CrystalType.WIDE -> 0.95f
    CrystalType.TALL -> 1.08f
    CrystalType.GOLDEN -> 1.02f
    CrystalType.REFLECTING_BLUE -> 1.01f
    CrystalType.PINK_SPIKE -> 1.12f
    CrystalType.EMERALD_BLOCK -> 0.98f
    CrystalType.FADE_TWIST -> 1.08f
    CrystalType.LEGENDARY_AURORA -> 1.02f
    CrystalType.LEGENDARY_HEART -> 1.02f
    CrystalType.LEGENDARY_STAR -> 1.02f
}

private fun DrawScope.drawCrystalPlatform(
    cx: Float,
    bottom: Float,
    w: Float,
    h: Float,
    palette: CrystalPalette
) {
    val py = bottom + h * 0.085f
    val pw = w * 0.33f
    val ph = h * 0.030f

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = 0.38f), Color.Transparent),
            center = Offset(cx, py + ph),
            radius = pw
        ),
        topLeft = Offset(cx - pw, py - ph * 0.1f),
        size = Size(pw * 2f, ph * 2f)
    )

    val plate = Path().apply {
        moveTo(cx - pw * 0.88f, py)
        lineTo(cx - pw * 0.46f, py - ph * 0.75f)
        lineTo(cx + pw * 0.46f, py - ph * 0.75f)
        lineTo(cx + pw * 0.88f, py)
        lineTo(cx + pw * 0.42f, py + ph * 0.38f)
        lineTo(cx - pw * 0.42f, py + ph * 0.38f)
        close()
    }
    drawPath(
        plate,
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.ice.copy(alpha = 0.24f),
                palette.mid.copy(alpha = 0.16f),
                Color(0xFF07101D).copy(alpha = 0.92f)
            ),
            startY = py - ph,
            endY = py + ph
        )
    )
    drawPath(plate, color = palette.accent.copy(alpha = 0.10f), style = Stroke(width = 0.7.dp.toPx()))
}

private fun DrawScope.drawCrystalHalo(
    cx: Float,
    bottom: Float,
    w: Float,
    h: Float,
    palette: CrystalPalette,
    progress: Float
) {
    val center = Offset(cx, bottom - h * 0.22f)
    val radius = min(w, h) * 0.27f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                palette.glow.copy(alpha = 0.12f * progress),
                palette.light.copy(alpha = 0.06f * progress),
                Color.Transparent
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawBaseAura(
    cx: Float,
    bottom: Float,
    w: Float,
    h: Float,
    palette: CrystalPalette,
    progress: Float
) {
    val auraW = w * 0.26f
    val auraH = h * 0.05f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                palette.glow.copy(alpha = 0.16f * progress),
                palette.mid.copy(alpha = 0.06f * progress),
                Color.Transparent
            ),
            center = Offset(cx, bottom - h * 0.02f),
            radius = auraW
        ),
        topLeft = Offset(cx - auraW, bottom - auraH),
        size = Size(auraW * 2f, auraH * 2f)
    )
}

private fun DrawScope.drawCrystalCluster(
    cx: Float,
    bottom: Float,
    w: Float,
    h: Float,
    palette: CrystalPalette,
    spec: CrystalSpec
) {
    val crystalH = h * spec.height
    val crystalW = w * spec.width
    val top = bottom - crystalH
    val sideSpread = crystalW * spec.sideSpread

    // Back side shards.
    drawShard(
        tip = Offset(cx - sideSpread * 0.48f, bottom - crystalH * spec.leftShardHeight),
        leftBase = Offset(cx - sideSpread * 0.86f, bottom - crystalH * 0.02f),
        rightBase = Offset(cx - sideSpread * 0.14f, bottom - crystalH * 0.01f),
        ridge = Offset(cx - sideSpread * 0.46f, bottom - crystalH * 0.33f),
        palette = palette,
        alpha = 1.00f
    )
    drawShard(
        tip = Offset(cx + sideSpread * 0.48f, bottom - crystalH * spec.rightShardHeight),
        leftBase = Offset(cx + sideSpread * 0.14f, bottom - crystalH * 0.01f),
        rightBase = Offset(cx + sideSpread * 0.86f, bottom - crystalH * 0.02f),
        ridge = Offset(cx + sideSpread * 0.44f, bottom - crystalH * 0.46f),
        palette = palette,
        alpha = 0.98f
    )

    if (spec.extraShards) {
        drawShard(
            tip = Offset(cx - sideSpread * 0.80f, bottom - crystalH * 0.34f),
            leftBase = Offset(cx - sideSpread * 1.02f, bottom),
            rightBase = Offset(cx - sideSpread * 0.56f, bottom - crystalH * 0.01f),
            ridge = Offset(cx - sideSpread * 0.78f, bottom - crystalH * 0.20f),
            palette = palette,
            alpha = 0.86f
        )
        drawShard(
            tip = Offset(cx + sideSpread * 0.82f, bottom - crystalH * 0.33f),
            leftBase = Offset(cx + sideSpread * 0.56f, bottom - crystalH * 0.01f),
            rightBase = Offset(cx + sideSpread * 1.04f, bottom),
            ridge = Offset(cx + sideSpread * 0.80f, bottom - crystalH * 0.19f),
            palette = palette,
            alpha = 0.84f
        )
    }

    // Main upright crystal inspired by the original FrostMind look from the presentation.
    val tip = Offset(cx, top)
    val leftShoulder = Offset(cx - crystalW * 0.20f, top + crystalH * (0.16f + spec.bluntTop))
    val rightShoulder = Offset(cx + crystalW * 0.20f, top + crystalH * (0.16f + spec.bluntTop))
    val leftMid = Offset(cx - crystalW * 0.40f, top + crystalH * 0.54f)
    val rightMid = Offset(cx + crystalW * 0.40f, top + crystalH * 0.54f)
    val leftBase = Offset(cx - crystalW * 0.24f, bottom)
    val rightBase = Offset(cx + crystalW * 0.24f, bottom)
    val bottomPoint = Offset(cx, bottom + crystalH * 0.10f)
    val ridgeTop = Offset(cx + crystalW * 0.03f, top + crystalH * 0.28f)
    val ridgeBottom = Offset(cx + crystalW * 0.01f, bottom - crystalH * 0.04f)

    val silhouette = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(rightShoulder.x, rightShoulder.y)
        lineTo(rightMid.x, rightMid.y)
        lineTo(rightBase.x, rightBase.y)
        lineTo(bottomPoint.x, bottomPoint.y)
        lineTo(leftBase.x, leftBase.y)
        lineTo(leftMid.x, leftMid.y)
        lineTo(leftShoulder.x, leftShoulder.y)
        close()
    }
    drawPath(
        silhouette,
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.ice.copy(alpha = 0.99f),
                palette.light.copy(alpha = 0.90f),
                palette.mid.copy(alpha = 0.88f),
                palette.dark.copy(alpha = 0.90f),
                palette.darkest.copy(alpha = 0.82f)
            ),
            startY = top,
            endY = bottomPoint.y
        )
    )

    val leftFace = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(leftShoulder.x, leftShoulder.y)
        lineTo(leftMid.x, leftMid.y)
        lineTo(leftBase.x, leftBase.y)
        lineTo(ridgeBottom.x, ridgeBottom.y)
        lineTo(ridgeTop.x, ridgeTop.y)
        close()
    }
    drawPath(
        leftFace,
        brush = Brush.linearGradient(
            colors = listOf(
                palette.ice.copy(alpha = 0.96f),
                palette.light.copy(alpha = 0.74f),
                palette.mid.copy(alpha = 0.74f)
            ),
            start = tip,
            end = leftBase
        )
    )

    val rightFace = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(rightShoulder.x, rightShoulder.y)
        lineTo(rightMid.x, rightMid.y)
        lineTo(rightBase.x, rightBase.y)
        lineTo(ridgeBottom.x, ridgeBottom.y)
        lineTo(ridgeTop.x, ridgeTop.y)
        close()
    }
    drawPath(
        rightFace,
        brush = Brush.linearGradient(
            colors = listOf(
                palette.light.copy(alpha = 0.80f),
                palette.mid.copy(alpha = 0.82f),
                palette.darkest.copy(alpha = 0.82f)
            ),
            start = tip,
            end = rightBase
        )
    )

    val centerFacet = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(ridgeTop.x, ridgeTop.y)
        lineTo(ridgeBottom.x, ridgeBottom.y)
        lineTo(bottomPoint.x, bottomPoint.y)
        close()
    }
    drawPath(
        centerFacet,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.52f),
                palette.ice.copy(alpha = 0.34f),
                Color.Transparent
            ),
            startY = top,
            endY = bottom
        )
    )

    val innerFacetLeft = Path().apply {
        moveTo(cx - crystalW * 0.10f, top + crystalH * 0.22f)
        lineTo(cx - crystalW * 0.02f, top + crystalH * 0.35f)
        lineTo(cx - crystalW * 0.12f, top + crystalH * 0.56f)
        lineTo(cx - crystalW * 0.20f, top + crystalH * 0.42f)
        close()
    }
    drawPath(innerFacetLeft, color = Color.White.copy(alpha = 0.18f))

    val innerFacetRight = Path().apply {
        moveTo(cx + crystalW * 0.08f, top + crystalH * 0.34f)
        lineTo(cx + crystalW * 0.24f, top + crystalH * 0.48f)
        lineTo(cx + crystalW * 0.08f, top + crystalH * 0.72f)
        close()
    }
    drawPath(innerFacetRight, color = palette.dark.copy(alpha = 0.26f))

    val prismFacet = Path().apply {
        moveTo(cx - crystalW * 0.03f, top + crystalH * 0.39f)
        lineTo(cx + crystalW * 0.13f, top + crystalH * 0.49f)
        lineTo(cx + crystalW * 0.02f, top + crystalH * 0.64f)
        lineTo(cx - crystalW * 0.10f, top + crystalH * 0.54f)
        close()
    }
    drawPath(prismFacet, color = palette.light.copy(alpha = 0.20f))

    drawPath(silhouette, color = palette.accent.copy(alpha = 0.26f), style = Stroke(width = 0.75.dp.toPx()))

    // Small crystal base cluster.
    val base = Path().apply {
        moveTo(cx - crystalW * 0.74f, bottom - crystalH * 0.02f)
        lineTo(cx - crystalW * 0.44f, bottom + crystalH * 0.04f)
        lineTo(cx - crystalW * 0.10f, bottom + crystalH * 0.05f)
        lineTo(cx + crystalW * 0.10f, bottom + crystalH * 0.05f)
        lineTo(cx + crystalW * 0.44f, bottom + crystalH * 0.04f)
        lineTo(cx + crystalW * 0.74f, bottom - crystalH * 0.02f)
        lineTo(cx + crystalW * 0.20f, bottom - crystalH * 0.08f)
        lineTo(cx - crystalW * 0.20f, bottom - crystalH * 0.08f)
        close()
    }
    drawPath(
        base,
        brush = Brush.horizontalGradient(
            colors = listOf(
                palette.darkest.copy(alpha = 0.62f),
                palette.light.copy(alpha = 0.34f),
                palette.dark.copy(alpha = 0.56f)
            )
        )
    )
}

private fun DrawScope.drawShard(
    tip: Offset,
    leftBase: Offset,
    rightBase: Offset,
    ridge: Offset,
    palette: CrystalPalette,
    alpha: Float
) {
    val body = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo((tip.x + rightBase.x) / 2f, tip.y + (rightBase.y - tip.y) * 0.22f)
        lineTo(rightBase.x, rightBase.y)
        lineTo(leftBase.x, leftBase.y)
        lineTo((tip.x + leftBase.x) / 2f, tip.y + (leftBase.y - tip.y) * 0.22f)
        close()
    }
    drawPath(
        body,
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.ice.copy(alpha = 0.72f * alpha),
                palette.light.copy(alpha = 0.64f * alpha),
                palette.mid.copy(alpha = 0.78f * alpha),
                palette.dark.copy(alpha = 0.88f * alpha)
            ),
            startY = tip.y,
            endY = leftBase.y
        )
    )

    val leftFace = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo((tip.x + leftBase.x) / 2f, tip.y + (leftBase.y - tip.y) * 0.22f)
        lineTo(leftBase.x, leftBase.y)
        lineTo(ridge.x, ridge.y)
        close()
    }
    val rightFace = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo((tip.x + rightBase.x) / 2f, tip.y + (rightBase.y - tip.y) * 0.22f)
        lineTo(rightBase.x, rightBase.y)
        lineTo(ridge.x, ridge.y)
        close()
    }
    drawPath(leftFace, color = palette.ice.copy(alpha = 0.30f * alpha))
    drawPath(rightFace, color = palette.darkest.copy(alpha = 0.34f * alpha))
    val colorFacet = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(ridge.x, ridge.y)
        lineTo((leftBase.x + rightBase.x) / 2f, (leftBase.y + rightBase.y) / 2f)
        close()
    }
    drawPath(colorFacet, color = palette.mid.copy(alpha = 0.22f * alpha))
    drawPath(body, color = palette.accent.copy(alpha = 0.20f * alpha), style = Stroke(width = 0.55.dp.toPx()))
}

private fun DrawScope.drawCrystalGlints(
    cx: Float,
    bottom: Float,
    w: Float,
    h: Float,
    palette: CrystalPalette,
    phase: Float
) {
    val crystalH = h * 0.74f
    val top = bottom - crystalH
    val alpha = sin(phase * PI.toFloat()).coerceAtLeast(0f)
    val minDim = min(w, h)

    // In small Garden/Select previews the glints looked like random white dots.
    // Keep those tiny crystals clean; animations remain on larger views.
    if (minDim < 280f) return

    val points = listOf(
        Offset(cx - w * 0.11f, top + crystalH * 0.26f),
        Offset(cx + w * 0.10f, top + crystalH * 0.33f),
        Offset(cx + w * 0.01f, top + crystalH * 0.13f)
    )

    points.forEachIndexed { index, p ->
        val local = ((phase + index * 0.24f) % 1f)
        val a = sin(local * PI.toFloat()).coerceAtLeast(0f) * 0.46f
        val r = minDim * (0.010f + index * 0.002f)
        drawCircle(color = palette.accent.copy(alpha = a), center = p, radius = r)

        if (minDim > 125f) {
            val lineLen = r * 1.65f
            drawLine(
                color = palette.accent.copy(alpha = a * 0.72f),
                start = Offset(p.x - lineLen, p.y),
                end = Offset(p.x + lineLen, p.y),
                strokeWidth = 0.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = palette.accent.copy(alpha = a * 0.72f),
                start = Offset(p.x, p.y - lineLen),
                end = Offset(p.x, p.y + lineLen),
                strokeWidth = 0.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    // Minimal radiant rays for bigger views only; short enough to avoid the old "stick" problem.
    if (minDim > 310f) {
        val center = Offset(cx, top + crystalH * 0.38f)
        val rayAlpha = 0.18f * alpha
        val rayLen = minDim * 0.085f
        val rays = listOf(
            Offset(0f, -rayLen),
            Offset(rayLen * 0.75f, -rayLen * 0.35f),
            Offset(-rayLen * 0.75f, -rayLen * 0.25f),
            Offset(rayLen * 0.55f, rayLen * 0.45f),
            Offset(-rayLen * 0.55f, rayLen * 0.45f)
        )
        rays.forEach { v ->
            drawLine(
                color = palette.accent.copy(alpha = rayAlpha),
                start = Offset(center.x + v.x * 0.35f, center.y + v.y * 0.35f),
                end = Offset(center.x + v.x, center.y + v.y),
                strokeWidth = 0.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
