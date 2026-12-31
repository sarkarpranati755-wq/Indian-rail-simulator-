package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RunSummary
import com.example.ui.theme.AspectGreen
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitPanel
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RajdhaniCrimson
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SteelMuted
import kotlin.math.abs

@Composable
fun JourneyDebriefScreen(
    summary: RunSummary,
    onDriveAgain: () -> Unit,
    onReturnHub: () -> Unit,
) {
    BackHandler(onBack = onReturnHub)

    val gradeColor = when (summary.grade) {
        "A+", "A" -> AspectGreen
        "B" -> SignalAmber
        else -> RajdhaniCrimson
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.debrief_title).uppercase(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = SignalAmber,
                    )
                    Text(
                        text = "${summary.route.trainNumber} • ${summary.route.trainName}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SteelMuted,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(CockpitPanel)
                            .border(4.dp, gradeColor, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = summary.grade,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 46.sp,
                                color = gradeColor,
                            )
                            Text(
                                text = "${summary.overallScore}/100",
                                fontFamily = MonoFontFamily,
                                fontSize = 12.sp,
                                color = ChalkWhite,
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CockpitPanel)
                        .border(1.dp, CockpitBorder, RoundedCornerShape(14.dp))
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    DebriefMetric("DIST", "${summary.distanceDrivenKm.toInt()} km")
                    DebriefMetric("MAX SPD", "${summary.maxSpeedKmh.toInt()} km/h")
                    DebriefMetric("SMOOTH", "${summary.smoothnessScore}%", AspectGreen)
                    DebriefMetric(
                        "ALERTS",
                        "${summary.overspeedCount + summary.spadCount}",
                        if (summary.overspeedCount + summary.spadCount == 0) AspectGreen else RajdhaniCrimson,
                    )
                }
            }

            item {
                Text(
                    text = "STATION STOPPING ACCURACY",
                    style = MaterialTheme.typography.labelLarge,
                    color = SignalAmber,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            items(summary.stopResults, key = { it.station.index }) { stop ->
                val absErr = abs(stop.errorMeters)
                val offsetLabel = when {
                    absErr < 1f -> "ON MARK"
                    stop.errorMeters > 0f -> "+${stop.errorMeters.toInt()}m OVER"
                    else -> "${stop.errorMeters.toInt()}m SHORT"
                }
                val accent = when {
                    stop.score >= 88 -> AspectGreen
                    stop.score >= 70 -> SignalAmber
                    else -> RajdhaniCrimson
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CockpitPanel)
                        .border(1.dp, CockpitBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "${stop.station.name} (${stop.station.code})",
                            fontWeight = FontWeight.SemiBold,
                            color = ChalkWhite,
                        )
                        Text(
                            text = "Platform ${stop.station.platformNumber} • $offsetLabel",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = SteelMuted,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stop.accuracyLabel,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = accent,
                        )
                        Text(
                            text = "${stop.score} pts",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = ChalkWhite,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onReturnHub,
                border = BorderStroke(1.dp, CockpitBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ChalkWhite),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("debrief_hub_button"),
            ) {
                Text(
                    text = stringResource(R.string.debrief_return_hub).uppercase(),
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
            Button(
                onClick = onDriveAgain,
                colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = ObsidianBg),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("debrief_replay_button"),
            ) {
                Text(
                    text = stringResource(R.string.debrief_drive_again).uppercase(),
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
        }
    }
}

@Composable
private fun DebriefMetric(
    label: String,
    value: String,
    valueColor: Color = ChalkWhite,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = valueColor,
        )
        Text(
            text = label,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = SteelMuted,
        )
    }
}
