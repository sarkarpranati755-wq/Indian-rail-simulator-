package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.SignalAspect
import com.example.data.TerrainFeature
import com.example.data.WeatherCondition
import com.example.engine.CabTelemetry
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed procedural first-person Indian Railways cab perspective renderer.
 * Dynamically renders sky/weather, Sahyadri/coastal terrain, viaducts, tunnels,
 * broad-gauge steel tracks, OHE catenary masts, 4-aspect signals, yellow IR station
 * name boards, monsoon rain streaks, and twin sweeping windshield wipers.
 */
@Composable
fun CabViewportCanvas(
    telemetry: CabTelemetry,
    weather: WeatherCondition,
    hasOhe: Boolean,
    modifier: Modifier = Modifier,
) {
    var animTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val startNs = withFrameNanos { it }
        while (true) {
            withFrameNanos { nowNs ->
                animTime = (nowNs - startNs) / 1_000_000_000f
            }
        }
    }

    val boardTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#111827")
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
        }
    }

    val boardSubPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#1E293B")
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val dist = telemetry.distanceM
        val speedNorm = (telemetry.speedKmh / 130f).coerceIn(0f, 1.2f)

        // Subtle high-speed cab sway & rail vibration
        val swayX = sin(animTime * (2.5f + speedNorm * 6f)) * speedNorm * 5f
        val swayY = cos(animTime * (5f + speedNorm * 10f)) * speedNorm * 2.5f
        val horizonY = h * 0.44f + swayY
        val vanishX = w * 0.50f + swayX
        val inTunnel = telemetry.terrainFeature == TerrainFeature.TUNNEL

        // 1. Sky & atmospheric gradient
        drawSkyAndMountains(w, h, horizonY, vanishX, weather, inTunnel, telemetry.terrainFeature, dist)

        // 2. Ground / viaduct deck / ballast bed
        drawGroundAndBallast(w, h, horizonY, vanishX, telemetry.terrainFeature, weather, inTunnel)

        // 3. Approaching station platform & iconic yellow IR name board
        val nextSt = telemetry.nextStation
        val distToSt = telemetry.distanceToNextStationM
        if (nextSt != null && distToSt in -80f..260f && !inTunnel) {
            drawStationPlatform(
                w, h, horizonY, vanishX, distToSt,
                nextSt.name.uppercase(), nextSt.code, nextSt.platformNumber,
                boardTextPaint, boardSubPaint,
            )
        }

        // 4. Perspective broad-gauge tracks & sleepers
        drawTracks(w, h, horizonY, vanishX, dist, inTunnel, telemetry.headlightHigh)

        // 5. Overhead Equipment (OHE) catenary masts & contact wires
        if (hasOhe && !inTunnel) {
            drawOheMasts(w, h, horizonY, vanishX, dist)
        }

        // 6. Tunnel arch ribs rushing past when inside tunnel
        if (inTunnel) {
            drawTunnelRibs(w, h, horizonY, vanishX, dist, telemetry.headlightHigh)
        }

        // 7. Trackside 4-aspect Indian Railways color-light signal
        if (telemetry.signalDistanceM in 2f..240f) {
            drawSignalPost(w, h, horizonY, vanishX, telemetry.signalDistanceM, telemetry.signalAspect)
        }

        // 8. Speed restriction caution board if active
        telemetry.speedLimitLabel?.let { label ->
            drawCautionBoard(w, h, horizonY, vanishX, dist, label, boardTextPaint)
        }

        // 9. Twin locomotive headlight cones (stronger in tunnel/monsoon/dusk)
        if (telemetry.headlightHigh && (inTunnel || weather != WeatherCondition.CLEAR)) {
            drawHeadlightCone(w, h, horizonY, vanishX, inTunnel)
        }

        // 10. Monsoon rain streaks hitting windshield
        if (weather == WeatherCondition.MONSOON && !inTunnel) {
            drawMonsoonRain(w, h, animTime, speedNorm)
        }

        // 11. Twin windshield wipers
        drawWipers(w, h, animTime, telemetry.wiperActive)

        // 12. Cab steel windshield frame & subtle sun-visor tint
        drawCabFrame(w, h, telemetry.isWheelSlipping, telemetry.isOverspeeding, animTime)
    }
}

private fun DrawScope.drawSkyAndMountains(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    weather: WeatherCondition,
    inTunnel: Boolean,
    terrain: TerrainFeature,
    dist: Float,
) {
    if (inTunnel) {
        drawRect(color = Color(0xFF07090F), size = Size(w, h))
        return
    }

    val skyColors = when (weather) {
        WeatherCondition.MONSOON -> listOf(Color(0xFF1A2934), Color(0xFF334B54), Color(0xFF5D7678))
        WeatherCondition.DUSK -> listOf(Color(0xFF181938), Color(0xFF6B2F45), Color(0xFFE07A38), Color(0xFFF6C26B))
        WeatherCondition.CLEAR -> listOf(Color(0xFF1D4E89), Color(0xFF4A90B8), Color(0xFFA7D3E3))
    }
    drawRect(
        brush = Brush.verticalGradient(skyColors, startY = 0f, endY = horizonY + 18f),
        size = Size(w, horizonY + 18f),
    )

    // Sun / dawn glow
    val sunColor = when (weather) {
        WeatherCondition.DUSK -> Color(0xFFFFD07B).copy(alpha = 0.85f)
        WeatherCondition.CLEAR -> Color(0xFFFFF3C4).copy(alpha = 0.90f)
        WeatherCondition.MONSOON -> Color(0xFFBBD1D6).copy(alpha = 0.25f)
    }
    val sunCenter = Offset(vanishX + w * 0.14f, horizonY - h * 0.10f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(sunColor, Color.Transparent),
            center = sunCenter,
            radius = w * 0.26f,
        ),
        center = sunCenter,
        radius = w * 0.26f,
    )

    // Distant Sahyadri hills / ridge silhouette with slow parallax
    val ridgeColorBack = when (weather) {
        WeatherCondition.MONSOON -> Color(0xFF203A38)
        WeatherCondition.DUSK -> Color(0xFF2A1E30)
        WeatherCondition.CLEAR -> Color(0xFF3A606E)
    }
    val ridgeColorFront = when (weather) {
        WeatherCondition.MONSOON -> Color(0xFF18312B)
        WeatherCondition.DUSK -> Color(0xFF1D1B22)
        WeatherCondition.CLEAR -> Color(0xFF2C503C)
    }
    val parallax = (dist * 0.015f) % w
    val backPath = Path().apply {
        moveTo(0f, horizonY + 8f)
        val steps = 10
        for (i in 0..steps) {
            val x = (i.toFloat() / steps) * w
            val peak = sin((x + parallax * 0.35f) * 0.012f) * (if (terrain == TerrainFeature.GHAT_CLIFF) 58f else 28f)
            val y = horizonY - 26f - abs(peak)
            lineTo(x, y)
        }
        lineTo(w, horizonY + 8f)
        close()
    }
    drawPath(backPath, color = ridgeColorBack)

    val frontPath = Path().apply {
        moveTo(0f, horizonY + 12f)
        val steps = 8
        for (i in 0..steps) {
            val x = (i.toFloat() / steps) * w
            val peak = cos((x + parallax) * 0.018f) * (if (terrain == TerrainFeature.GHAT_CLIFF) 42f else 18f)
            lineTo(x, horizonY - 12f - abs(peak))
        }
        lineTo(w, horizonY + 12f)
        close()
    }
    drawPath(frontPath, color = ridgeColorFront)
}

private fun DrawScope.drawGroundAndBallast(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    terrain: TerrainFeature,
    weather: WeatherCondition,
    inTunnel: Boolean,
) {
    val groundColor = when {
        inTunnel -> Color(0xFF12161E)
        terrain == TerrainFeature.VIADUCT -> if (weather == WeatherCondition.DUSK) Color(0xFF263147) else Color(0xFF2D5566)
        weather == WeatherCondition.MONSOON -> Color(0xFF1E3324)
        weather == WeatherCondition.DUSK -> Color(0xFF2D281E)
        else -> Color(0xFF3E5931)
    }
    drawRect(
        color = groundColor,
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY),
    )

    // Viaduct concrete deck parapets on left & right
    if (terrain == TerrainFeature.VIADUCT && !inTunnel) {
        val parapet = Path().apply {
            moveTo(vanishX - w * 0.07f, horizonY)
            lineTo(w * -0.08f, h)
            lineTo(w * 1.08f, h)
            lineTo(vanishX + w * 0.07f, horizonY)
            close()
        }
        drawPath(parapet, color = Color(0xFF64748B))
    }

    // Crushed stone ballast trapezoid
    val ballastPath = Path().apply {
        moveTo(vanishX - w * 0.036f, horizonY)
        lineTo(vanishX + w * 0.036f, horizonY)
        lineTo(w * 0.94f, h)
        lineTo(w * 0.06f, h)
        close()
    }
    drawPath(
        ballastPath,
        brush = Brush.verticalGradient(
            listOf(Color(0xFF2B2F36), Color(0xFF3D3C38), Color(0xFF23252A)),
            startY = horizonY,
            endY = h,
        ),
    )
}

private fun DrawScope.drawTracks(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    dist: Float,
    inTunnel: Boolean,
    headlightHigh: Boolean,
) {
    val spanY = h - horizonY
    val nearHalfGauge = w * 0.25f
    val farHalfGauge = w * 0.011f

    // Concrete sleepers rushing toward camera with true inverse-depth spacing
    val sleeperSpacingM = 3.5f
    val count = 26
    val offsetM = dist % sleeperSpacingM
    for (i in 0 until count) {
        val z = ((i * sleeperSpacingM) + (sleeperSpacingM - offsetM)).coerceAtLeast(1.6f)
        val p = (6.5f / z).coerceIn(0f, 1.4f) // 0 = horizon, 1 = bottom
        if (p > 1.05f) continue
        val y = horizonY + p * p * spanY
        val halfW = farHalfGauge + (nearHalfGauge - farHalfGauge) * (p * p) * 1.45f
        val thickness = (1.5f + p * p * 11f)
        drawLine(
            color = if (inTunnel) Color(0xFF2F343D) else Color(0xFF56585E),
            start = Offset(vanishX - halfW, y),
            end = Offset(vanishX + halfW, y),
            strokeWidth = thickness,
        )
    }

    // Steel rails (twin gleaming ribbons)
    val railColor = if (inTunnel && headlightHigh) Color(0xFFCBD5E1) else Color(0xFF94A3B8)
    val railGlow = Color(0xFFE2E8F0)
    // Left rail
    drawLine(railColor, Offset(vanishX - farHalfGauge, horizonY), Offset(vanishX - nearHalfGauge, h), strokeWidth = 7f)
    drawLine(railGlow, Offset(vanishX - farHalfGauge, horizonY), Offset(vanishX - nearHalfGauge, h), strokeWidth = 2.2f)
    // Right rail
    drawLine(railColor, Offset(vanishX + farHalfGauge, horizonY), Offset(vanishX + nearHalfGauge, h), strokeWidth = 7f)
    drawLine(railGlow, Offset(vanishX + farHalfGauge, horizonY), Offset(vanishX + nearHalfGauge, h), strokeWidth = 2.2f)
}

private fun DrawScope.drawOheMasts(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    dist: Float,
) {
    val spanY = h - horizonY
    val mastSpacingM = 34f
    val offsetM = dist % mastSpacingM
    val mastColor = Color(0xFF263042)

    // Overhead contact wire converging cleanly to horizon
    drawLine(
        color = Color(0xFF1F2937),
        start = Offset(vanishX, horizonY - 12f),
        end = Offset(vanishX, 0f),
        strokeWidth = 2.4f,
    )

    for (i in 0 until 6) {
        val z = (i * mastSpacingM) + (mastSpacingM - offsetM)
        val p = (12f / z.coerceAtLeast(3f)).coerceIn(0f, 1.35f)
        if (p < 0.08f || p > 1.25f) continue
        val groundY = horizonY + p * p * spanY
        val sideOffset = (w * 0.045f) + (w * 0.36f) * p
        val mastTopY = groundY - (h * 0.42f * p + 26f)
        val mastWidth = (2.5f + p * 8f)

        // Left & right portals
        drawLine(mastColor, Offset(vanishX - sideOffset, groundY), Offset(vanishX - sideOffset, mastTopY), strokeWidth = mastWidth)
        drawLine(mastColor, Offset(vanishX + sideOffset, groundY), Offset(vanishX + sideOffset, mastTopY), strokeWidth = mastWidth)
        // Cross cantilever arm
        val armY = mastTopY + (groundY - mastTopY) * 0.18f
        drawLine(mastColor, Offset(vanishX - sideOffset, armY), Offset(vanishX + sideOffset, armY), strokeWidth = mastWidth * 0.72f)
    }
}

private fun DrawScope.drawTunnelRibs(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    dist: Float,
    headlightHigh: Boolean,
) {
    val ribSpacing = 12f
    val offset = dist % ribSpacing
    for (i in 0 until 8) {
        val z = (i * ribSpacing) + (ribSpacing - offset)
        val p = (7.5f / z.coerceAtLeast(2.2f)).coerceIn(0.05f, 1.4f)
        val radiusX = (w * 0.08f) + (w * 0.62f * p)
        val radiusY = (h * 0.10f) + (h * 0.62f * p)
        val alpha = if (headlightHigh) (0.18f + p * 0.4f).coerceAtMost(0.65f) else 0.14f
        drawArc(
            color = Color(0xFF475569).copy(alpha = alpha),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(vanishX - radiusX, horizonY - radiusY * 0.72f),
            size = Size(radiusX * 2f, radiusY * 1.44f),
            style = Stroke(width = 6f + p * 18f),
        )
    }
}

private fun DrawScope.drawStationPlatform(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    distToStation: Float,
    stationName: String,
    stationCode: String,
    platformNumber: Int,
    boardTextPaint: Paint,
    boardSubPaint: Paint,
) {
    val z = (distToStation + 35f).coerceAtLeast(14f)
    val p = (24f / z).coerceIn(0.08f, 1.15f)
    val y = horizonY + p * p * (h - horizonY)
    val leftEdge = vanishX + (w * 0.055f) + (w * 0.25f) * p
    val platWidth = w * 0.45f
    val platHeight = 30f + p * 48f

    // Platform concrete block + yellow tactile line
    drawRect(
        color = Color(0xFF475569),
        topLeft = Offset(leftEdge, y - platHeight * 0.35f),
        size = Size(platWidth, platHeight),
    )
    drawRect(
        color = Color(0xFFFACC15),
        topLeft = Offset(leftEdge, y - platHeight * 0.35f),
        size = Size(10f + p * 10f, platHeight * 0.16f),
    )

    // Corrugated platform canopy roof
    val canopyTop = y - platHeight * 1.85f
    drawLine(Color(0xFF334155), Offset(leftEdge + 18f * p, y - platHeight * 0.35f), Offset(leftEdge + 18f * p, canopyTop), strokeWidth = 4f + p * 6f)
    drawRect(
        color = Color(0xFF1E3A5F),
        topLeft = Offset(leftEdge - 6f * p, canopyTop - 8f * p),
        size = Size(platWidth, 14f + p * 14f),
    )

    // Iconic Bright-Yellow Indian Railways Station Name Board
    if (p > 0.28f) {
        val boardW = (110f + p * 140f).coerceAtMost(w * 0.42f)
        val boardH = (32f + p * 38f)
        val bx = (leftEdge + 14f * p).coerceAtMost(w - boardW - 12f)
        val by = y - platHeight * 1.45f
        drawRoundRect(
            color = Color(0xFFFACC15),
            topLeft = Offset(bx, by),
            size = Size(boardW, boardH),
            cornerRadius = CornerRadius(4f, 4f),
        )
        drawRoundRect(
            color = Color(0xFF111827),
            topLeft = Offset(bx, by),
            size = Size(boardW, boardH),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 3f),
        )
        boardTextPaint.textSize = (boardH * 0.38f).coerceIn(10f, 28f)
        boardSubPaint.textSize = (boardH * 0.23f).coerceIn(8f, 16f)
        drawContext.canvas.nativeCanvas.drawText(
            stationName.take(14),
            bx + boardW * 0.5f,
            by + boardH * 0.48f,
            boardTextPaint,
        )
        drawContext.canvas.nativeCanvas.drawText(
            "$stationCode  •  PF $platformNumber",
            bx + boardW * 0.5f,
            by + boardH * 0.80f,
            boardSubPaint,
        )
    }
}

private fun DrawScope.drawSignalPost(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    signalDist: Float,
    aspect: SignalAspect,
) {
    val p = (20f / signalDist.coerceAtLeast(10f)).coerceIn(0.10f, 1.05f)
    val groundY = horizonY + p * p * (h - horizonY)
    val x = vanishX - (w * 0.065f) - (w * 0.28f) * p
    val postH = 38f + p * 120f
    val headW = 11f + p * 20f
    val headH = 26f + p * 46f

    // Zebra post
    drawLine(Color(0xFFCBD5E1), Offset(x, groundY), Offset(x, groundY - postH), strokeWidth = 2.5f + p * 5f)
    // Signal black hood
    drawRoundRect(
        color = Color(0xFF090D16),
        topLeft = Offset(x - headW / 2f, groundY - postH - headH * 0.65f),
        size = Size(headW, headH),
        cornerRadius = CornerRadius(headW * 0.45f, headW * 0.45f),
    )

    val lampColor = when (aspect) {
        SignalAspect.GREEN -> Color(0xFF22C55E)
        SignalAspect.YELLOW -> Color(0xFFFACC15)
        SignalAspect.DOUBLE_YELLOW -> Color(0xFFFACC15)
        SignalAspect.RED -> Color(0xFFEF4444)
    }
    val lampY = when (aspect) {
        SignalAspect.GREEN -> groundY - postH - headH * 0.45f
        SignalAspect.YELLOW, SignalAspect.DOUBLE_YELLOW -> groundY - postH - headH * 0.22f
        SignalAspect.RED -> groundY - postH + headH * 0.08f
    }
    val glowRadius = (headW * 1.45f).coerceAtLeast(8f)
    drawCircle(
        brush = Brush.radialGradient(listOf(lampColor.copy(alpha = 0.7f), Color.Transparent), Offset(x, lampY), glowRadius),
        radius = glowRadius,
        center = Offset(x, lampY),
    )
    drawCircle(color = lampColor, radius = headW * 0.28f, center = Offset(x, lampY))

    if (aspect == SignalAspect.DOUBLE_YELLOW) {
        val topY = groundY - postH - headH * 0.48f
        drawCircle(color = lampColor, radius = headW * 0.24f, center = Offset(x, topY))
    }
}

private fun DrawScope.drawCautionBoard(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    dist: Float,
    label: String,
    textPaint: Paint,
) {
    // Draw subtle roadside triangular caution indicator repeating mildly in restricted zones
    val z = 95f - (dist % 95f)
    val p = (18f / z.coerceAtLeast(16f)).coerceIn(0.15f, 0.85f)
    if (p < 0.25f) return
    val groundY = horizonY + p * p * (h - horizonY)
    val x = vanishX + (w * 0.09f) + (w * 0.30f) * p
    val bw = 38f + p * 38f
    val bh = 18f + p * 18f
    drawLine(Color(0xFF94A3B8), Offset(x, groundY), Offset(x, groundY - bh * 2.2f), strokeWidth = 3f)
    drawRoundRect(
        color = Color(0xFFF5B82E),
        topLeft = Offset(x - bw / 2f, groundY - bh * 2.6f),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(4f, 4f),
    )
    textPaint.textSize = (bh * 0.56f).coerceIn(9f, 16f)
    drawContext.canvas.nativeCanvas.drawText(label.take(7), x, groundY - bh * 1.92f, textPaint)
}

private fun DrawScope.drawHeadlightCone(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    inTunnel: Boolean,
) {
    val coneAlpha = if (inTunnel) 0.24f else 0.14f
    val path = Path().apply {
        moveTo(w * 0.32f, h)
        lineTo(vanishX - w * 0.06f, horizonY)
        lineTo(vanishX + w * 0.06f, horizonY)
        lineTo(w * 0.68f, h)
        close()
    }
    drawPath(
        path,
        brush = Brush.verticalGradient(
            listOf(Color(0xFFFFF5CC).copy(alpha = 0.04f), Color(0xFFFFF0B8).copy(alpha = coneAlpha)),
            startY = horizonY,
            endY = h,
        ),
    )
}

private fun DrawScope.drawMonsoonRain(
    w: Float,
    h: Float,
    time: Float,
    speedNorm: Float,
) {
    val dropCount = 38
    val rainColor = Color(0xFFD8ECF2).copy(alpha = 0.36f)
    for (i in 0 until dropCount) {
        val seed = i * 73.13f
        val xBase = ((seed * 19.7f) % w)
        val fallSpeed = 0.85f + (i % 5) * 0.14f + speedNorm * 0.7f
        val y = ((time * fallSpeed * h + seed * 11f) % (h + 60f)) - 30f
        val slant = 12f + speedNorm * 22f
        val length = 22f + speedNorm * 28f
        drawLine(
            color = rainColor,
            start = Offset(xBase, y),
            end = Offset(xBase - slant, y + length),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawWipers(
    w: Float,
    h: Float,
    time: Float,
    active: Boolean,
) {
    val angle = if (active) {
        (sin(time * 4.8f) * 0.68f - 0.1f)
    } else {
        -0.95f
    }
    val pivots = listOf(w * 0.28f, w * 0.72f)
    val len = h * 0.48f
    pivots.forEach { px ->
        val py = h + 10f
        val tipX = px + sin(angle.toDouble()).toFloat() * len
        val tipY = py - cos(angle.toDouble()).toFloat() * len
        drawLine(
            color = Color(0xFF0F172A),
            start = Offset(px, py),
            end = Offset(tipX, tipY),
            strokeWidth = 7f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color(0xFF475569),
            start = Offset(px, py),
            end = Offset(tipX, tipY),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawCabFrame(
    w: Float,
    h: Float,
    wheelSlip: Boolean,
    overspeed: Boolean,
    time: Float,
) {
    // Upper cab visor shadow
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF0A0F1A).copy(alpha = 0.72f), Color.Transparent),
            startY = 0f,
            endY = h * 0.14f,
        ),
        size = Size(w, h * 0.14f),
    )
    // Lower dashboard cowl edge
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color.Transparent, Color(0xFF0A0F1A)),
            startY = h * 0.86f,
            endY = h,
        ),
        topLeft = Offset(0f, h * 0.86f),
        size = Size(w, h * 0.14f),
    )
    // Side pillars
    drawRect(color = Color(0xFF0C121E), topLeft = Offset.Zero, size = Size(12f, h))
    drawRect(color = Color(0xFF0C121E), topLeft = Offset(w - 12f, 0f), size = Size(12f, h))

    // Subtle pulsing alert border on overspeed or wheel slip
    if (overspeed || wheelSlip) {
        val pulse = (0.35f + 0.45f * abs(sin(time * 7f))).coerceIn(0f, 0.85f)
        val alertColor = if (overspeed) Color(0xFFE0433E) else Color(0xFFF5B82E)
        drawRect(
            color = alertColor.copy(alpha = pulse),
            style = Stroke(width = 8f),
            size = Size(w, h),
        )
    }
}
