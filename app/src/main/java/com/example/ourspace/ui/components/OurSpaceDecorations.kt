package com.example.ourspace.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ourspace.ui.theme.BlancoHumo
import com.example.ourspace.ui.theme.BordeAmatista
import com.example.ourspace.ui.theme.DoradoChampan
import com.example.ourspace.ui.theme.LavandaPastel
import com.example.ourspace.ui.theme.MoradoAmatista
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class StarPoint(
    val xRatio: Float,
    val yRatio: Float,
    val radiusDp: Float,
    val color: Color,
    val groupA: Boolean
)

private val AmbientStars = listOf(
    StarPoint(0.10f, 0.08f, 1.3f, BlancoHumo, true),
    StarPoint(0.26f, 0.05f, 0.9f, LavandaPastel, false),
    StarPoint(0.48f, 0.09f, 1.1f, DoradoChampan, true),
    StarPoint(0.74f, 0.06f, 1.4f, BlancoHumo, false),
    StarPoint(0.90f, 0.11f, 1.0f, LavandaPastel, true),
    StarPoint(0.07f, 0.24f, 1.0f, DoradoChampan, false),
    StarPoint(0.92f, 0.27f, 1.3f, BlancoHumo, false),
    StarPoint(0.14f, 0.42f, 0.9f, LavandaPastel, true),
    StarPoint(0.86f, 0.46f, 1.1f, DoradoChampan, true),
    StarPoint(0.08f, 0.63f, 1.2f, BlancoHumo, false),
    StarPoint(0.91f, 0.68f, 0.9f, LavandaPastel, false),
    StarPoint(0.18f, 0.81f, 1.1f, DoradoChampan, true),
    StarPoint(0.54f, 0.86f, 0.9f, BlancoHumo, false),
    StarPoint(0.84f, 0.83f, 1.3f, LavandaPastel, true)
)

@Composable
fun StarfieldBackground(
    modifier: Modifier = Modifier,
    glowCenterYRatio: Float = 0.14f
) {
    val transition = rememberInfiniteTransition(label = "starfieldTransition")

    val alphaGroupA by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starAlphaA"
    )

    val alphaGroupB by transition.animateFloat(
        initialValue = 0.80f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starAlphaB"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Resplandor ambiental en Morado Amatista
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    MoradoAmatista.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * glowCenterYRatio),
                radius = w * 0.85f
            ),
            center = Offset(w * 0.5f, h * glowCenterYRatio),
            radius = w * 0.85f
        )

        // Puntos estelares con parpadeo alternado
        AmbientStars.forEach { star ->
            val currentAlpha = if (star.groupA) alphaGroupA else alphaGroupB
            drawCircle(
                color = star.color.copy(alpha = currentAlpha),
                radius = star.radiusDp.dp.toPx(),
                center = Offset(w * star.xRatio, h * star.yRatio)
            )
        }
    }
}

/**
 * Dibuja líneas sutiles de hoja de carta junto con ilustraciones lineales
 * de una lili (esquina superior derecha) y una gerbera (esquina inferior izquierda).
 */
fun Modifier.botanicalStationeryBackground(
    showRuledLines: Boolean = true
): Modifier = this.drawWithCache {
    val lineStroke = 0.7.dp.toPx()
    val flowerStroke = 1.15.dp.toPx()
    val thinStroke = 0.85.dp.toPx()

    // Geometría cacheada de una lili (6 pétalos estilizados apuntados)
    val lilyCenter = Offset(size.width * 0.88f, size.height * 0.11f)
    val lilyRadius = 64.dp.toPx()
    val lilyPetals = (0 until 6).map { index ->
        val angleRad = (index * 60.0 - 15.0) * PI / 180.0
        val perpRad = angleRad + PI / 2.0
        val tip = Offset(
            x = lilyCenter.x + (lilyRadius * cos(angleRad)).toFloat(),
            y = lilyCenter.y + (lilyRadius * sin(angleRad)).toFloat()
        )
        val midDist = lilyRadius * 0.52f
        val spread = lilyRadius * 0.24f
        val ctrl1 = Offset(
            x = lilyCenter.x + (midDist * cos(angleRad) + spread * cos(perpRad)).toFloat(),
            y = lilyCenter.y + (midDist * sin(angleRad) + spread * sin(perpRad)).toFloat()
        )
        val ctrl2 = Offset(
            x = lilyCenter.x + (midDist * cos(angleRad) - spread * cos(perpRad)).toFloat(),
            y = lilyCenter.y + (midDist * sin(angleRad) - spread * sin(perpRad)).toFloat()
        )
        Path().apply {
            moveTo(lilyCenter.x, lilyCenter.y)
            quadraticBezierTo(ctrl1.x, ctrl1.y, tip.x, tip.y)
            quadraticBezierTo(ctrl2.x, ctrl2.y, lilyCenter.x, lilyCenter.y)
        }
    }

    // Geometría cacheada de una gerbera (16 pétalos radiales finos)
    val gerberaCenter = Offset(size.width * 0.11f, size.height * 0.90f)
    val gerberaRadius = 62.dp.toPx()
    val gerberaPetals = (0 until 16).map { index ->
        val angleRad = (index * 22.5) * PI / 180.0
        val perpRad = angleRad + PI / 2.0
        val tip = Offset(
            x = gerberaCenter.x + (gerberaRadius * cos(angleRad)).toFloat(),
            y = gerberaCenter.y + (gerberaRadius * sin(angleRad)).toFloat()
        )
        val midDist = gerberaRadius * 0.65f
        val spread = gerberaRadius * 0.11f
        val ctrl1 = Offset(
            x = gerberaCenter.x + (midDist * cos(angleRad) + spread * cos(perpRad)).toFloat(),
            y = gerberaCenter.y + (midDist * sin(angleRad) + spread * sin(perpRad)).toFloat()
        )
        val ctrl2 = Offset(
            x = gerberaCenter.x + (midDist * cos(angleRad) - spread * cos(perpRad)).toFloat(),
            y = gerberaCenter.y + (midDist * sin(angleRad) - spread * sin(perpRad)).toFloat()
        )
        Path().apply {
            moveTo(gerberaCenter.x, gerberaCenter.y)
            quadraticBezierTo(ctrl1.x, ctrl1.y, tip.x, tip.y)
            quadraticBezierTo(ctrl2.x, ctrl2.y, gerberaCenter.x, gerberaCenter.y)
        }
    }

    onDrawBehind {
        // 1. Líneas horizontales de papelería
        if (showRuledLines) {
            val spacing = 28.dp.toPx()
            val startY = 84.dp.toPx()
            val endY = size.height - 32.dp.toPx()
            val marginX = 24.dp.toPx()
            var currentY = startY
            while (currentY < endY) {
                drawLine(
                    color = BordeAmatista.copy(alpha = 0.22f),
                    start = Offset(marginX, currentY),
                    end = Offset(size.width - marginX, currentY),
                    strokeWidth = lineStroke
                )
                currentY += spacing
            }
        }

        // 2. Lili en la esquina superior derecha
        drawLilyWatermark(
            center = lilyCenter,
            radius = lilyRadius,
            petals = lilyPetals,
            strokeWidth = flowerStroke,
            thinStroke = thinStroke
        )

        // 3. Gerbera en la esquina inferior izquierda
        drawGerberaWatermark(
            center = gerberaCenter,
            radius = gerberaRadius,
            petals = gerberaPetals,
            strokeWidth = flowerStroke,
            thinStroke = thinStroke
        )
    }
}

private fun DrawScope.drawLilyWatermark(
    center: Offset,
    radius: Float,
    petals: List<Path>,
    strokeWidth: Float,
    thinStroke: Float
) {
    val petalColor = LavandaPastel.copy(alpha = 0.085f)
    val accentColor = DoradoChampan.copy(alpha = 0.11f)

    petals.forEach { path ->
        drawPath(
            path = path,
            color = petalColor,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }

    // Estambres característicos de la lili
    for (i in -1..1) {
        val angle = (-135.0 + i * 18.0) * PI / 180.0
        val end = Offset(
            x = center.x + (radius * 0.42f * cos(angle)).toFloat(),
            y = center.y + (radius * 0.42f * sin(angle)).toFloat()
        )
        drawLine(
            color = accentColor,
            start = center,
            end = end,
            strokeWidth = thinStroke,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = accentColor,
            radius = 2.dp.toPx(),
            center = end
        )
    }
}

private fun DrawScope.drawGerberaWatermark(
    center: Offset,
    radius: Float,
    petals: List<Path>,
    strokeWidth: Float,
    thinStroke: Float
) {
    val petalColor = DoradoChampan.copy(alpha = 0.08f)
    val ringColor = LavandaPastel.copy(alpha = 0.10f)

    petals.forEach { path ->
        drawPath(
            path = path,
            color = petalColor,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }

    // Centro doble característico de la gerbera
    drawCircle(
        color = ringColor,
        radius = radius * 0.24f,
        center = center,
        style = Stroke(width = strokeWidth)
    )
    drawCircle(
        color = petalColor,
        radius = radius * 0.13f,
        center = center,
        style = Stroke(width = thinStroke)
    )
}