package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AnnouncementLanguage
import com.example.data.CareerStats
import com.example.data.RailRoutesCatalog
import com.example.data.RouteDefinition
import com.example.data.WeatherCondition
import com.example.ui.theme.AspectGreen
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitPanel
import com.example.ui.theme.CockpitPanelElevated
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OheCyan
import com.example.ui.theme.RajdhaniCrimson
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SteelMuted

@Composable
fun DispatchHubScreen(
    selectedRoute: RouteDefinition,
    selectedWeather: WeatherCondition,
    careerStats: CareerStats,
    onSelectRoute: (RouteDefinition) -> Unit,
    onSelectWeather: (WeatherCondition) -> Unit,
    onSelectLanguage: (AnnouncementLanguage) -> Unit,
    onStartRun: () -> Unit,
    onOpenPaBoard: () -> Unit,
) {
    val routes = RailRoutesCatalog.routes

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    HeroBannerHeader()
                }

                item {
                    CareerStatsStrip(careerStats = careerStats)
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.hub_weather_label).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = SteelMuted,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            WeatherCondition.entries.forEach { weather ->
                                val selected = weather == selectedWeather
                                val icon = when (weather) {
                                    WeatherCondition.CLEAR -> Icons.Filled.WbSunny
                                    WeatherCondition.MONSOON -> Icons.Filled.Cloud
                                    WeatherCondition.DUSK -> Icons.Filled.WbTwilight
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectWeather(weather) },
                                    label = {
                                        Text(
                                            text = weather.label,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SignalAmber,
                                        selectedLabelColor = ObsidianBg,
                                        selectedLeadingIconColor = ObsidianBg,
                                        containerColor = CockpitPanel,
                                        labelColor = ChalkWhite,
                                        iconColor = SteelMuted,
                                    ),
                                    modifier = Modifier.testTag("weather_chip_${weather.name.lowercase()}"),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.hub_announcement_lang).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = SteelMuted,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AnnouncementLanguage.entries.forEach { lang ->
                                val selected = lang == careerStats.preferredLanguage
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectLanguage(lang) },
                                    label = {
                                        Text(
                                            text = lang.label,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Campaign,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = OheCyan,
                                        selectedLabelColor = ObsidianBg,
                                        selectedLeadingIconColor = ObsidianBg,
                                        containerColor = CockpitPanel,
                                        labelColor = ChalkWhite,
                                        iconColor = SteelMuted,
                                    ),
                                    modifier = Modifier.testTag("lang_chip_${lang.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.hub_select_corridor).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = SignalAmber,
                        )
                        Text(
                            text = "${routes.size} SERVICES",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = SteelMuted,
                        )
                    }
                }

                items(routes, key = { it.id }) { route ->
                    RouteCorridorCard(
                        route = route,
                        isSelected = route.id == selectedRoute.id,
                        onSelect = { onSelectRoute(route) },
                    )
                }
            }
        }

        // Bottom docked primary dispatch bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = Color(0xFF0B111E).copy(alpha = 0.96f),
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, CockpitBorder),
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onOpenPaBoard,
                    border = BorderStroke(1.dp, CockpitBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ChalkWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("open_pa_board_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = "Station PA Console",
                        tint = SignalAmber,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.hub_pa_board),
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                }

                Button(
                    onClick = onStartRun,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SignalAmber,
                        contentColor = ObsidianBg,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("start_run_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${stringResource(R.string.hub_start_run).uppercase()} • ${selectedRoute.trainNumber}",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        letterSpacing = 0.6.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBannerHeader() {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_rajdhani)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, CockpitBorder, RoundedCornerShape(18.dp)),
    ) {
        AsyncImage(
            model = R.drawable.img_hero_rajdhani,
            contentDescription = "Indian express train crossing a Sahyadri viaduct at golden sunrise",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBg.copy(alpha = 0.25f),
                            ObsidianBg.copy(alpha = 0.55f),
                            ObsidianBg.copy(alpha = 0.94f),
                        ),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ObsidianBg.copy(alpha = 0.78f))
                .border(1.dp, SignalAmber.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(AspectGreen),
            )
            Text(
                text = "BROAD GAUGE • 25kV AC",
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                color = ChalkWhite,
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.hub_tagline),
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 1.4.sp,
                color = SignalAmber,
            )
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.displayLarge,
                color = ChalkWhite,
            )
            Text(
                text = "Twin-pipe air brakes • Ghat gradients • Bilingual PA",
                style = MaterialTheme.typography.bodyMedium,
                color = ChalkWhite.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun CareerStatsStrip(careerStats: CareerStats) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CockpitPanel)
            .border(1.dp, CockpitBorder, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        StatPill("DISTANCE", "${careerStats.totalKmDriven.toInt()} km")
        StatPill("RUNS", "${careerStats.runsCompleted}")
        StatPill("BEST GRADE", careerStats.bestGrade, valueColor = SignalAmber)
        StatPill("PERFECT", "${careerStats.perfectStops}", valueColor = AspectGreen)
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    valueColor: Color = ChalkWhite,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = valueColor,
        )
        Text(
            text = label,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
            color = SteelMuted,
        )
    }
}

@Composable
private fun RouteCorridorCard(
    route: RouteDefinition,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(route.thumbnailRes)
    } else {
        null
    }

    val borderColor = if (isSelected) SignalAmber else CockpitBorder
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("route_card_${route.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) CockpitPanelElevated else CockpitPanel,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(108.dp)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(10.dp)),
            ) {
                AsyncImage(
                    model = route.thumbnailRes,
                    contentDescription = route.trainName,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(RajdhaniCrimson)
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = route.trainNumber,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = ChalkWhite,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = route.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (isSelected) SignalAmber else ChalkWhite,
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.Train,
                            contentDescription = "Selected corridor",
                            tint = SignalAmber,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = route.trainName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ChalkWhite.copy(alpha = 0.9f),
                    maxLines = 1,
                )
                Text(
                    text = route.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    color = SteelMuted,
                    maxLines = 2,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MiniSpec(Icons.Filled.Route, "${route.displayTotalKm} km")
                    MiniSpec(Icons.Filled.Speed, "${route.loco.maxSpeedKmh.toInt()}")
                    MiniSpec(Icons.Filled.Terrain, "${route.stations.size} stops")
                }
            }
        }
    }
}

@Composable
private fun MiniSpec(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SignalAmber,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text = label,
            fontFamily = MonoFontFamily,
            fontSize = 10.sp,
            color = SteelMuted,
        )
    }
}
