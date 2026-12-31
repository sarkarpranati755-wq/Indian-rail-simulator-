package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AnnouncementEvent
import com.example.data.AnnouncementLanguage
import com.example.data.CareerStats
import com.example.data.RailRoutesCatalog
import com.example.data.RouteDefinition
import com.example.data.StationStop
import com.example.ui.components.PlatformLedBanner
import com.example.ui.theme.AspectGreen
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitPanel
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OheCyan
import com.example.ui.theme.RajdhaniCrimson
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SteelMuted

@Composable
fun StationPaBoardScreen(
    careerStats: CareerStats,
    activeAnnouncement: AnnouncementEvent?,
    isSpeaking: Boolean,
    onSelectLanguage: (AnnouncementLanguage) -> Unit,
    onVolumesChange: (Float, Float) -> Unit,
    onToggleMute: () -> Unit,
    onPlayStationAnnouncement: (RouteDefinition, StationStop, String) -> Unit,
    onPlayGuardWhistle: () -> Unit,
    onPlayHornSample: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("pa_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChalkWhite)
                }
                Column {
                    Text(
                        text = stringResource(R.string.pa_board_title).uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = SignalAmber,
                    )
                    Text(
                        text = stringResource(R.string.pa_board_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 11.sp,
                        color = SteelMuted,
                    )
                }
            }
            IconButton(onClick = onToggleMute, modifier = Modifier.testTag("pa_mute_button")) {
                Icon(
                    imageVector = if (careerStats.audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Toggle mute",
                    tint = if (careerStats.audioMuted) RajdhaniCrimson else ChalkWhite,
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 680.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                PlatformLedBanner(
                    announcement = activeAnnouncement,
                    isSpeaking = isSpeaking,
                )
            }

            // Voice & Volume Controls Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CockpitPanel)
                        .border(1.dp, CockpitBorder, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "ANNOUNCEMENT LANGUAGE",
                        style = MaterialTheme.typography.labelLarge,
                        color = SignalAmber,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AnnouncementLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = lang == careerStats.preferredLanguage,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text(lang.label, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OheCyan,
                                    selectedLabelColor = ObsidianBg,
                                    containerColor = ObsidianBg,
                                    labelColor = ChalkWhite,
                                ),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("PA VOICE VOLUME", style = MaterialTheme.typography.labelLarge, fontSize = 11.sp, color = SteelMuted)
                        Text("${(careerStats.paVolume * 100).toInt()}%", fontFamily = MonoFontFamily, fontSize = 11.sp, color = ChalkWhite)
                    }
                    Slider(
                        value = careerStats.paVolume,
                        onValueChange = { onVolumesChange(careerStats.sfxVolume, it) },
                        colors = SliderDefaults.colors(thumbColor = SignalAmber, activeTrackColor = SignalAmber),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("LOCO & RAIL SFX", style = MaterialTheme.typography.labelLarge, fontSize = 11.sp, color = SteelMuted)
                        Text("${(careerStats.sfxVolume * 100).toInt()}%", fontFamily = MonoFontFamily, fontSize = 11.sp, color = ChalkWhite)
                    }
                    Slider(
                        value = careerStats.sfxVolume,
                        onValueChange = { onVolumesChange(it, careerStats.paVolume) },
                        colors = SliderDefaults.colors(thumbColor = AspectGreen, activeTrackColor = AspectGreen),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onPlayGuardWhistle,
                            border = BorderStroke(1.dp, AspectGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AspectGreen),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("test_whistle_button"),
                        ) {
                            Icon(Icons.Filled.Sports, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("GUARD WHISTLE", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onPlayHornSample(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = ObsidianBg),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("test_horn_button"),
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WAP-7 HORN", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Station Announcements per Route
            RailRoutesCatalog.routes.forEach { route ->
                item(key = "hdr_${route.id}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${route.trainNumber} • ${route.trainName.uppercase()}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SignalAmber,
                        )
                    }
                }
                items(route.stations, key = { "${route.id}_${it.index}" }) { station ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = CockpitPanel,
                        border = BorderStroke(1.dp, CockpitBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = "${station.name} (${station.code})",
                                        fontWeight = FontWeight.Bold,
                                        color = ChalkWhite,
                                    )
                                    Text(
                                        text = "${station.hindiName} • Platform ${station.platformNumber}",
                                        fontSize = 12.sp,
                                        color = SteelMuted,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = null,
                                    tint = SignalAmber,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { onPlayStationAnnouncement(route, station, "APPROACH") },
                                    border = BorderStroke(1.dp, SignalAmber.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SignalAmber),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("ARRIVING", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                OutlinedButton(
                                    onClick = { onPlayStationAnnouncement(route, station, "ARRIVAL") },
                                    border = BorderStroke(1.dp, OheCyan.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OheCyan),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("AT PF ${station.platformNumber}", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                OutlinedButton(
                                    onClick = { onPlayStationAnnouncement(route, station, "DEPART") },
                                    border = BorderStroke(1.dp, AspectGreen.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AspectGreen),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("DEPART", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
