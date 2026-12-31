package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SignalAspect
import com.example.ui.theme.AspectGreen
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitPanel
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GaugeTick
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OheCyan
import com.example.ui.theme.RajdhaniCrimson
import com.example.ui.theme.SignageYellow
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SteelMuted
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SpeedometerGauge(
    speedKmh: Float,
    speedLimitKmh: Float,
    maxScaleKmh: Float = 160f,
    isOverspeeding: Boolean,
    modifier: Modifier = Modifier,
) {
    val animatedSpeed by animateFloatAsState(
        targetValue = speedKmh.coerceIn(0f, maxScaleKmh),
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.85f),
        label = "speed_gauge",
    )

    val speedColor = when {
        isOverspeeding -> RajdhaniCrimson
        speedKmh > speedLimitKmh * 0.90f -> SignalAmber
        else -> ChalkWhite
    }

    Box(
        modifier = modifier
            .size(144.dp)
            .clip(CircleShape)
            .background(CockpitPanel)
            .border(1.5.dp, if (isOverspeeding) RajdhaniCrimson else CockpitBorder, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val startAngle = 135f
            val sweepTotal = 270f
            val strokeW = 10.dp.toPx()
            val arcSize = Size(size.width - strokeW, size.height - strokeW)
            val topLeft = Offset(strokeW / 2f, strokeW / 2f)

            // Base gauge track
            drawArc(
                color = CockpitBorder,
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round),
            )

            // Speed limit overspeed warning wedge
            val limitFrac = (speedLimitKmh / maxScaleKmh).coerceIn(0f, 1f)
            drawArc(
                color = RajdhaniCrimson.copy(alpha = 0.55f),
                startAngle = startAngle + sweepTotal * limitFrac,
                sweepAngle = sweepTotal * (1f - limitFrac),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW * 0.7f, cap = StrokeCap.Butt),
            )

            // Active speed arc
            val speedFrac = (animatedSpeed / maxScaleKmh).coerceIn(0f, 1f)
            val arcColor = when {
                isOverspeeding -> RajdhaniCrimson
                speedKmh > speedLimitKmh * 0.90f -> SignalAmber
                else -> AspectGreen
            }
            drawArc(
                color = arcColor,
                startAngle = startAngle,
                sweepAngle = sweepTotal * speedFrac,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round),
            )

            // Speed limit marker dot
            val limitRad = ((startAngle + sweepTotal * limitFrac) * PI / 180.0)
            val r = (size.minDimension - strokeW) / 2f
            val cx = size.width / 2f
            val cy = size.height / 2f
            drawCircle(
                color = SignageYellow,
                radius = 4.5.dp.toPx(),
                center = Offset(
                    cx + (r * cos(limitRad)).toFloat(),
                    cy + (r * sin(limitRad)).toFloat(),
                ),
            )

            // Tick marks every 20 km/h
            for (spd in 0..maxScaleKmh.toInt() step 20) {
                val frac = spd / maxScaleKmh
                val rad = ((startAngle + sweepTotal * frac) * PI / 180.0)
                val innerR = r - 11.dp.toPx()
                val outerR = r - 6.dp.toPx()
                drawLine(
                    color = if (spd % 40 == 0) ChalkWhite.copy(alpha = 0.7f) else GaugeTick,
                    start = Offset(cx + (innerR * cos(rad)).toFloat(), cy + (innerR * sin(rad)).toFloat()),
                    end = Offset(cx + (outerR * cos(rad)).toFloat(), cy + (outerR * sin(rad)).toFloat()),
                    strokeWidth = if (spd % 40 == 0) 2.dp.toPx() else 1.2.dp.toPx(),
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = speedKmh.toInt().toString(),
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                color = speedColor,
            )
            Text(
                text = "KM/H",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = SteelMuted,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isOverspeeding) RajdhaniCrimson else Color(0xFF0A0F1A))
                    .padding(horizontal = 6.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "LIM ${speedLimitKmh.toInt()}",
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    color = if (isOverspeeding) ChalkWhite else SignageYellow,
                )
            }
        }
    }
}

@Composable
fun AirBrakePressurePanel(
    bpPressure: Float,
    bcPressure: Float,
    tractiveKn: Float,
    maxTractiveKn: Float,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CockpitPanel)
            .border(1.dp, CockpitBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PressureBarRow(
            label = "BP",
            valueText = String.format("%.1f", bpPressure),
            fraction = (bpPressure / 5.0f).coerceIn(0f, 1f),
            barColor = if (bpPressure < 3.5f) RajdhaniCrimson else OheCyan,
        )
        PressureBarRow(
            label = "BC",
            valueText = String.format("%.1f", bcPressure),
            fraction = (bcPressure / 4.4f).coerceIn(0f, 1f),
            barColor = if (bcPressure > 2.8f) RajdhaniCrimson else SignalAmber,
        )
        val teFrac = (kotlin.math.abs(tractiveKn) / maxTractiveKn.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val isRegen = tractiveKn < -1f
        PressureBarRow(
            label = if (isRegen) "DB" else "TE",
            valueText = "${kotlin.math.abs(tractiveKn).toInt()}kN",
            fraction = teFrac,
            barColor = if (isRegen) OheCyan else AspectGreen,
        )
    }
}

@Composable
private fun PressureBarRow(
    label: String,
    valueText: String,
    fraction: Float,
    barColor: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = SteelMuted,
            )
            Text(
                text = valueText,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = ChalkWhite,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFF0A0F1A)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(barColor),
            )
        }
    }
}

@Composable
fun SignalAspectMiniBox(
    aspect: SignalAspect,
    distanceM: Float,
    modifier: Modifier = Modifier,
) {
    val activeColor = when (aspect) {
        SignalAspect.GREEN -> AspectGreen
        SignalAspect.YELLOW, SignalAspect.DOUBLE_YELLOW -> SignageYellow
        SignalAspect.RED -> RajdhaniCrimson
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CockpitPanel)
            .border(1.dp, activeColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier
                .width(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color(0xFF070A10))
                .padding(vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (aspect == SignalAspect.GREEN) AspectGreen else Color(0xFF1F2937)),
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(
                        if (aspect == SignalAspect.YELLOW || aspect == SignalAspect.DOUBLE_YELLOW) SignageYellow else Color(0xFF1F2937),
                    ),
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (aspect == SignalAspect.RED) RajdhaniCrimson else Color(0xFF1F2937)),
            )
        }
        Column {
            Text(
                text = aspect.label,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 12.sp,
                color = activeColor,
            )
            Text(
                text = "${distanceM.toInt().coerceAtLeast(0)} m",
                fontFamily = MonoFontFamily,
                fontSize = 11.sp,
                color = ChalkWhite,
            )
        }
    }
}
