package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.FruitType
import com.example.game.SpecialType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FruitSprite(
    fruit: FruitType,
    special: SpecialType = SpecialType.NONE,
    modifier: Modifier = Modifier,
) {
    val pulseTransition = rememberInfiniteTransition(label = "specialPulse")
    val spin by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "discoSpin"
    )
    val glow by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wrappedGlow"
    )

    Canvas(modifier = modifier) {
        if (special == SpecialType.COLOR_BOMB) {
            drawDiscoBerry(spin)
            return@Canvas
        }

        if (special == SpecialType.WRAPPED) {
            drawWrappedAura(fruit.primaryColor, glow)
        }

        when (fruit) {
            FruitType.STRAWBERRY -> drawStrawberry()
            FruitType.ORANGE -> drawOrange()
            FruitType.LEMON -> drawLemon()
            FruitType.APPLE -> drawGreenApple()
            FruitType.BLUEBERRY -> drawBlueberry()
            FruitType.GRAPE -> drawGrape()
        }

        when (special) {
            SpecialType.STRIPED_H -> drawStripesOverlay(horizontal = true, glow = glow)
            SpecialType.STRIPED_V -> drawStripesOverlay(horizontal = false, glow = glow)
            SpecialType.WRAPPED -> drawWrappedRim(glow)
            else -> Unit
        }
    }
}

private fun DrawScope.drawStrawberry() {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    // Soft drop shadow
    drawOval(
        color = Color(0x40000000),
        topLeft = Offset(w * 0.22f, h * 0.84f),
        size = Size(w * 0.56f, h * 0.11f)
    )

    // Plump heart-like strawberry body
    val body = Path().apply {
        moveTo(cx, h * 0.90f)
        cubicTo(w * 0.16f, h * 0.72f, w * 0.08f, h * 0.36f, w * 0.30f, h * 0.25f)
        cubicTo(w * 0.42f, h * 0.19f, w * 0.58f, h * 0.19f, w * 0.70f, h * 0.25f)
        cubicTo(w * 0.92f, h * 0.36f, w * 0.84f, h * 0.72f, cx, h * 0.90f)
        close()
    }
    drawPath(
        path = body,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF6D8A), Color(0xFFFF2450), Color(0xFFAB0026)),
            center = Offset(w * 0.40f, h * 0.40f),
            radius = w * 0.55f
        )
    )
    drawPath(body, color = Color(0xFF7D001C), style = Stroke(width = w * 0.025f))

    // Golden seeds
    val seedCoords = listOf(
        0.34f to 0.46f, 0.50f to 0.44f, 0.66f to 0.46f,
        0.41f to 0.59f, 0.59f to 0.59f,
        0.33f to 0.68f, 0.50f to 0.72f, 0.67f to 0.68f,
    )
    for ((sx, sy) in seedCoords) {
        drawOval(
            color = Color(0xFFFFD86A),
            topLeft = Offset(w * sx - w * 0.026f, h * sy - h * 0.036f),
            size = Size(w * 0.052f, h * 0.072f)
        )
    }

    // Glossy specular shine
    drawOval(
        color = Color(0xAAFFFFFF),
        topLeft = Offset(w * 0.24f, h * 0.32f),
        size = Size(w * 0.17f, h * 0.11f)
    )
    drawCircle(Color(0xD8FFFFFF), radius = w * 0.032f, center = Offset(w * 0.27f, h * 0.47f))

    // Leaf crown
    val leaves = Path().apply {
        moveTo(cx, h * 0.25f)
        lineTo(w * 0.24f, h * 0.19f)
        lineTo(w * 0.36f, h * 0.28f)
        lineTo(w * 0.40f, h * 0.11f)
        lineTo(cx, h * 0.22f)
        lineTo(w * 0.60f, h * 0.11f)
        lineTo(w * 0.64f, h * 0.28f)
        lineTo(w * 0.76f, h * 0.19f)
        close()
    }
    drawPath(
        leaves,
        brush = Brush.verticalGradient(listOf(Color(0xFF7BFF5C), Color(0xFF1F9A1D)))
    )
    drawPath(leaves, color = Color(0xFF145E12), style = Stroke(width = w * 0.022f))
    // Tiny stem
    drawLine(
        color = Color(0xFF145E12),
        start = Offset(cx, h * 0.19f),
        end = Offset(w * 0.54f, h * 0.08f),
        strokeWidth = w * 0.048f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawOrange() {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h * 0.54f
    val r = w * 0.36f

    drawOval(
        color = Color(0x40000000),
        topLeft = Offset(w * 0.22f, h * 0.85f),
        size = Size(w * 0.56f, h * 0.10f)
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD373), Color(0xFFFF8614), Color(0xFFC44200)),
            center = Offset(cx - r * 0.28f, cy - r * 0.32f),
            radius = r * 1.45f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = Color(0xFF8F2E00),
        radius = r,
        center = Offset(cx, cy),
        style = Stroke(width = w * 0.025f)
    )

    // Subtle citrus peel dimples
    val dimples = listOf(0.62f to 0.45f, 0.70f to 0.56f, 0.61f to 0.69f, 0.52f to 0.74f)
    for ((dx, dy) in dimples) {
        drawCircle(Color(0x55AA3800), radius = w * 0.019f, center = Offset(w * dx, h * dy))
    }

    // Glossy highlight arc
    drawOval(
        color = Color(0xB5FFFFFF),
        topLeft = Offset(w * 0.25f, h * 0.29f),
        size = Size(w * 0.20f, h * 0.12f)
    )
    drawCircle(Color(0xCCFFFFFF), radius = w * 0.028f, center = Offset(w * 0.24f, h * 0.46f))

    // Stem & juicy green leaf
    drawLine(
        color = Color(0xFF5A330B),
        start = Offset(cx, h * 0.20f),
        end = Offset(w * 0.51f, h * 0.10f),
        strokeWidth = w * 0.048f,
        cap = StrokeCap.Round
    )
    val leaf = Path().apply {
        moveTo(cx, h * 0.19f)
        quadraticTo(w * 0.64f, h * 0.05f, w * 0.78f, h * 0.16f)
        quadraticTo(w * 0.66f, h * 0.27f, cx, h * 0.19f)
        close()
    }
    drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF8CFF52), Color(0xFF1F9A1D))))
    drawPath(leaf, Color(0xFF145E12), style = Stroke(width = w * 0.02f))
}

private fun DrawScope.drawLemon() {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h * 0.52f

    drawOval(
        color = Color(0x40000000),
        topLeft = Offset(w * 0.22f, h * 0.83f),
        size = Size(w * 0.56f, h * 0.10f)
    )

    rotate(degrees = -28f, pivot = Offset(cx, cy)) {
        val lemonPath = Path().apply {
            moveTo(w * 0.09f, cy)
            cubicTo(w * 0.18f, h * 0.22f, w * 0.82f, h * 0.22f, w * 0.91f, cy)
            cubicTo(w * 0.82f, h * 0.82f, w * 0.18f, h * 0.82f, w * 0.09f, cy)
            close()
        }
        drawPath(
            lemonPath,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFFB3), Color(0xFFFFE024), Color(0xFFD49600)),
                center = Offset(w * 0.38f, h * 0.39f),
                radius = w * 0.55f
            )
        )
        drawPath(lemonPath, Color(0xFF9C6D00), style = Stroke(width = w * 0.025f))
        drawOval(
            color = Color(0xCCFFFFFF),
            topLeft = Offset(w * 0.26f, h * 0.35f),
            size = Size(w * 0.26f, h * 0.10f)
        )
    }

    // Small twin mint leaves at top
    val leaf = Path().apply {
        moveTo(w * 0.45f, h * 0.24f)
        quadraticTo(w * 0.30f, h * 0.08f, w * 0.22f, h * 0.19f)
        quadraticTo(w * 0.34f, h * 0.28f, w * 0.45f, h * 0.24f)
        close()
    }
    drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF8CFF52), Color(0xFF219E1C))))
    drawPath(leaf, Color(0xFF145E12), style = Stroke(width = w * 0.02f))
}

private fun DrawScope.drawGreenApple() {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    drawOval(
        color = Color(0x40000000),
        topLeft = Offset(w * 0.22f, h * 0.85f),
        size = Size(w * 0.56f, h * 0.10f)
    )

    val apple = Path().apply {
        moveTo(cx, h * 0.28f)
        cubicTo(w * 0.34f, h * 0.16f, w * 0.10f, h * 0.28f, w * 0.15f, h * 0.62f)
        cubicTo(w * 0.19f, h * 0.84f, w * 0.39f, h * 0.90f, cx, h * 0.85f)
        cubicTo(w * 0.61f, h * 0.90f, w * 0.81f, h * 0.84f, w * 0.85f, h * 0.62f)
        cubicTo(w * 0.90f, h * 0.28f, w * 0.66f, h * 0.16f, cx, h * 0.28f)
        close()
    }
    drawPath(
        apple,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFBDFD8B), Color(0xFF4AD62D), Color(0xFF157A0F)),
            center = Offset(w * 0.36f, h * 0.38f),
            radius = w * 0.58f
        )
    )
    drawPath(apple, Color(0xFF10540B), style = Stroke(width = w * 0.025f))

    // Shine
    drawOval(
        color = Color(0xB8FFFFFF),
        topLeft = Offset(w * 0.24f, h * 0.34f),
        size = Size(w * 0.15f, h * 0.18f)
    )
    // Cute blush
    drawOval(
        color = Color(0x45FF597A),
        topLeft = Offset(w * 0.58f, h * 0.52f),
        size = Size(w * 0.15f, h * 0.10f)
    )
    // Stem
    drawLine(
        color = Color(0xFF5D3410),
        start = Offset(cx, h * 0.29f),
        end = Offset(w * 0.53f, h * 0.11f),
        strokeWidth = w * 0.052f,
        cap = StrokeCap.Round
    )
    val leaf = Path().apply {
        moveTo(w * 0.52f, h * 0.18f)
        quadraticTo(w * 0.67f, h * 0.05f, w * 0.78f, h * 0.18f)
        quadraticTo(w * 0.63f, h * 0.28f, w * 0.52f, h * 0.18f)
        close()
    }
    drawPath(leaf, Color(0xFF2EA826))
    drawPath(leaf, Color(0xFF10540B), style = Stroke(width = w * 0.02f))
}

private fun DrawScope.drawBlueberry() {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h * 0.55f
    val r = w * 0.35f

    drawOval(
        color = Color(0x40000000),
        topLeft = Offset(w * 0.22f, h * 0.85f),
        size = Size(w * 0.56f, h * 0.10f)
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF91C9FF), Color(0xFF2A7BFF), Color(0xFF0E328A)),
            center = Offset(cx - r * 0.26f, cy - r * 0.32f),
            radius = r * 1.45f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    drawCircle(Color(0xFF0A2469), radius = r, center = Offset(cx, cy), style = Stroke(w * 0.025f))

    // Iconic blueberry crown star
    val crown = Path().apply {
        moveTo(w * 0.37f, h * 0.28f)
        lineTo(w * 0.43f, h * 0.18f)
        lineTo(cx, h * 0.25f)
        lineTo(w * 0.57f, h * 0.18f)
        lineTo(w * 0.63f, h * 0.28f)
        quadraticTo(cx, h * 0.34f, w * 0.37f, h * 0.28f)
        close()
    }
    drawPath(crown, Color(0xFF183F9E))
    drawPath(crown, Color(0xFF0A2469), style = Stroke(width = w * 0.022f))

    // Glossy dual highlights
    drawOval(
        color = Color(0xC2FFFFFF),
        topLeft = Offset(w * 0.24f, h * 0.38f),
        size = Size(w * 0.18f, h * 0.12f)
    )
    drawCircle(Color(0xCCFFFFFF), radius = w * 0.032f, center = Offset(w * 0.27f, h * 0.56f))
}

private fun DrawScope.drawGrape() {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    drawOval(
        color = Color(0x40000000),
        topLeft = Offset(w * 0.24f, h * 0.85f),
        size = Size(w * 0.52f, h * 0.10f)
    )

    // Vine stem & curly leaf
    drawLine(
        color = Color(0xFF5D3410),
        start = Offset(cx, h * 0.24f),
        end = Offset(w * 0.52f, h * 0.10f),
        strokeWidth = w * 0.045f,
        cap = StrokeCap.Round
    )
    val leaf = Path().apply {
        moveTo(w * 0.50f, h * 0.17f)
        quadraticTo(w * 0.33f, h * 0.06f, w * 0.24f, h * 0.19f)
        quadraticTo(w * 0.37f, h * 0.28f, w * 0.50f, h * 0.17f)
        close()
    }
    drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF8CFF52), Color(0xFF1F9A1D))))
    drawPath(leaf, Color(0xFF145E12), style = Stroke(width = w * 0.02f))

    // Plump grape cluster (6 glossy orbs)
    val orbs = listOf(
        Triple(0.35f, 0.37f, 0.155f),
        Triple(0.65f, 0.37f, 0.155f),
        Triple(0.50f, 0.42f, 0.165f),
        Triple(0.37f, 0.57f, 0.155f),
        Triple(0.63f, 0.57f, 0.155f),
        Triple(0.50f, 0.72f, 0.165f),
    )
    for ((ox, oy, rad) in orbs) {
        val center = Offset(w * ox, h * oy)
        val r = w * rad
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFE3A8FF), Color(0xFF9C36FF), Color(0xFF530DA1)),
                center = Offset(center.x - r * 0.28f, center.y - r * 0.28f),
                radius = r * 1.45f
            ),
            radius = r,
            center = center
        )
        drawCircle(Color(0xFF390575), radius = r, center = center, style = Stroke(w * 0.02f))
        drawCircle(
            Color(0xCCFFFFFF),
            radius = r * 0.26f,
            center = Offset(center.x - r * 0.28f, center.y - r * 0.30f)
        )
    }
}

private fun DrawScope.drawStripesOverlay(horizontal: Boolean, glow: Float) {
    val w = size.width
    val h = size.height
    val color = Color.White.copy(alpha = 0.72f * glow)
    if (horizontal) {
        val ys = listOf(0.38f, 0.52f, 0.66f)
        for (yf in ys) {
            drawRoundRect(
                color = color,
                topLeft = Offset(w * 0.12f, h * yf),
                size = Size(w * 0.76f, h * 0.055f),
                cornerRadius = CornerRadius(w * 0.04f)
            )
        }
        // Directional chevron tips
        drawArrowTip(Offset(w * 0.06f, h * 0.55f), left = true, color = Color(0xFFFFF28A))
        drawArrowTip(Offset(w * 0.94f, h * 0.55f), left = false, color = Color(0xFFFFF28A))
    } else {
        val xs = listOf(0.35f, 0.48f, 0.61f)
        for (xf in xs) {
            drawRoundRect(
                color = color,
                topLeft = Offset(w * xf, h * 0.14f),
                size = Size(w * 0.055f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.04f)
            )
        }
        drawArrowTipVertical(Offset(w * 0.50f, h * 0.07f), up = true, color = Color(0xFFFFF28A))
        drawArrowTipVertical(Offset(w * 0.50f, h * 0.93f), up = false, color = Color(0xFFFFF28A))
    }
}

private fun DrawScope.drawArrowTip(tip: Offset, left: Boolean, color: Color) {
    val d = size.width * 0.08f * if (left) 1f else -1f
    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(tip.x + d, tip.y - size.height * 0.07f)
        lineTo(tip.x + d, tip.y + size.height * 0.07f)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawArrowTipVertical(tip: Offset, up: Boolean, color: Color) {
    val d = size.height * 0.08f * if (up) 1f else -1f
    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(tip.x - size.width * 0.07f, tip.y + d)
        lineTo(tip.x + size.width * 0.07f, tip.y + d)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawWrappedAura(accent: Color, glow: Float) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF188).copy(alpha = 0.85f * glow), accent.copy(alpha = 0.25f), Color.Transparent),
            center = Offset(cx, cy),
            radius = size.width * 0.52f
        ),
        radius = size.width * 0.52f,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawWrappedRim(glow: Float) {
    val r = size.minDimension * 0.44f
    drawCircle(
        color = Color(0xFFFFF394).copy(alpha = glow),
        radius = r,
        center = Offset(size.width / 2f, size.height / 2f),
        style = Stroke(width = size.minDimension * 0.07f)
    )
}

private fun DrawScope.drawDiscoBerry(spinDeg: Float) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.39f

    // Rainbow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xAAFFFFFF), Color(0x55FFD24C), Color.Transparent),
            center = Offset(cx, cy),
            radius = r * 1.32f
        ),
        radius = r * 1.32f,
        center = Offset(cx, cy)
    )

    // Chocolate-glossy core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF5D3A6E), Color(0xFF281236), Color(0xFF13061C)),
            center = Offset(cx - r * 0.25f, cy - r * 0.25f),
            radius = r * 1.35f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    drawCircle(Color(0xFFFFE57A), radius = r, center = Offset(cx, cy), style = Stroke(r * 0.12f))

    // Swirling rainbow candy dots
    val colors = listOf(
        Color(0xFFFF2A52),
        Color(0xFFFF8614),
        Color(0xFFFFE024),
        Color(0xFF4AD62D),
        Color(0xFF16B8FF),
        Color(0xFFB44CFF),
    )
    rotate(degrees = spinDeg, pivot = Offset(cx, cy)) {
        for (i in colors.indices) {
            val ang = (i * 60.0) * PI / 180.0
            val px = cx + (cos(ang) * r * 0.56f).toFloat()
            val py = cy + (sin(ang) * r * 0.56f).toFloat()
            drawCircle(colors[i], radius = r * 0.20f, center = Offset(px, py))
            drawCircle(Color(0xCCFFFFFF), radius = r * 0.07f, center = Offset(px - r * 0.05f, py - r * 0.05f))
        }
    }
    drawCircle(Color(0xFFFFFFFF), radius = r * 0.19f, center = Offset(cx, cy))
}
