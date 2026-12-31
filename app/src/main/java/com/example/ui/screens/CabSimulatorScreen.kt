package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DoorSliding
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnnouncementEvent
import com.example.data.BrakeLeverPosition
import com.example.data.RouteDefinition
import com.example.data.WeatherCondition
import com.example.engine.CabTelemetry
import com.example.ui.components.AirBrakePressurePanel
import com.example.ui.components.CabViewportCanvas
import com.example.ui.components.PlatformLedBanner
import com.example.ui.components.SignalAspectMiniBox
import com.example.ui.components.SpeedometerGauge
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
import com.example.ui.theme.SignageYellow
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SteelMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CabSimulatorScreen(
    route: RouteDefinition,
    weather: WeatherCondition,
    telemetry: CabTelemetry,
    announcement: AnnouncementEvent?,
    isSpeaking: Boolean,
    hornPressed: Boolean,
    audioMuted: Boolean,
    showRouteSheet: Boolean,
    onThrottleChange: (Int) -> Unit,
    onStepThrottle: (Int) -> Unit,
    onBrakeLeverChange: (BrakeLeverPosition) -> Unit,
    onDynamicBrakeChange: (Float) -> Unit,
    onToggleSanding: () -> Unit,
    onToggleWiper: () -> Unit,
    onToggleHeadlight: () -> Unit,
    onToggleDoors: () -> Unit,
    onHornPress: (Boolean) -> Unit,
    onTriggerAnnouncement: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleRouteSheet: (Boolean) -> Unit,
    onExitToHub: () -> Unit,
) {
    BackHandler {
        if (showRouteSheet) onToggleRouteSheet(false) else onExitToHub()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        val isWide = maxWidth >= 720.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight(),
                ) {
                    ViewportWithHud(
                        route = route,
                        weather = weather,
                        telemetry = telemetry,
                        audioMuted = audioMuted,
                        onToggleMute = onToggleMute,
                        onOpenRoute = { onToggleRouteSheet(true) },
                        onExit = onExitToHub,
                        modifier = Modifier.weight(1f),
                    )
                    PlatformLedBanner(
                        announcement = announcement,
                        isSpeaking = isSpeaking,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
                ControlDeckPanel(
                    route = route,
                    telemetry = telemetry,
                    hornPressed = hornPressed,
                    onThrottleChange = onThrottleChange,
                    onStepThrottle = onStepThrottle,
                    onBrakeLeverChange = onBrakeLeverChange,
                    onDynamicBrakeChange = onDynamicBrakeChange,
                    onToggleSanding = onToggleSanding,
                    onToggleWiper = onToggleWiper,
                    onToggleHeadlight = onToggleHeadlight,
                    onToggleDoors = onToggleDoors,
                    onHornPress = onHornPress,
                    onTriggerAnnouncement = onTriggerAnnouncement,
                    modifier = Modifier
                        .weight(0.85f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                ViewportWithHud(
                    route = route,
                    weather = weather,
                    telemetry = telemetry,
                    audioMuted = audioMuted,
                    onToggleMute = onToggleMute,
                    onOpenRoute = { onToggleRouteSheet(true) },
                    onExit = onExitToHub,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.45f),
                )
                PlatformLedBanner(
                    announcement = announcement,
                    isSpeaking = isSpeaking,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
                ControlDeckPanel(
                    route = route,
                    telemetry = telemetry,
                    hornPressed = hornPressed,
                    onThrottleChange = onThrottleChange,
                    onStepThrottle = onStepThrottle,
                    onBrakeLeverChange = onBrakeLeverChange,
                    onDynamicBrakeChange = onDynamicBrakeChange,
                    onToggleSanding = onToggleSanding,
                    onToggleWiper = onToggleWiper,
                    onToggleHeadlight = onToggleHeadlight,
                    onToggleDoors = onToggleDoors,
                    onHornPress = onHornPress,
                    onTriggerAnnouncement = onTriggerAnnouncement,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.55f)
                        .navigationBarsPadding(),
                )
            }
        }
    }

    if (showRouteSheet) {
        ModalBottomSheet(
            onDismissRequest = { onToggleRouteSheet(false) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF111827),
            contentColor = ChalkWhite,
        ) {
            RouteProgressSheetContent(
                route = route,
                telemetry = telemetry,
                onResume = { onToggleRouteSheet(false) },
                onExitRun = onExitToHub,
            )
        }
    }
}

@Composable
private fun ViewportWithHud(
    route: RouteDefinition,
    weather: WeatherCondition,
    telemetry: CabTelemetry,
    audioMuted: Boolean,
    onToggleMute: () -> Unit,
    onOpenRoute: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        CabViewportCanvas(
            telemetry = telemetry,
            weather = weather,
            hasOhe = route.loco.hasOhe,
        )

        // Top floating cab HUD overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.72f))
                        .testTag("cab_exit_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to dispatch hub",
                        tint = ChalkWhite,
                    )
                }

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianBg.copy(alpha = 0.78f))
                        .border(1.dp, CockpitBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = telemetry.nextStation?.let { "NEXT: ${it.name.uppercase()} (${it.code})" } ?: "TERMINUS",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = SignalAmber,
                    )
                    Text(
                        text = "${telemetry.distanceToNextStationM.toInt().coerceAtLeast(0)} m  •  ${telemetry.currentGradientLabel}",
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        color = ChalkWhite,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = onOpenRoute,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.72f))
                        .testTag("cab_route_map_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Map,
                        contentDescription = "Route progress and stations",
                        tint = SignalAmber,
                    )
                }
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.72f))
                        .testTag("cab_mute_button"),
                ) {
                    Icon(
                        imageVector = if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (audioMuted) "Unmute audio" else "Mute audio",
                        tint = if (audioMuted) RajdhaniCrimson else ChalkWhite,
                    )
                }
            }
        }

        // Dynamic status badges (Wheel Slip / Boarding / Overspeed)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (telemetry.isOverspeeding) {
                AlertPill("OVERSPEED • APPLY BRAKES", RajdhaniCrimson)
            }
            if (telemetry.isWheelSlipping) {
                AlertPill("WHEEL SLIP • ENGAGE SAND", SignalAmber, ObsidianBg)
            }
            if (telemetry.doorsOpen && telemetry.boardingRemainingSec > 0f) {
                AlertPill("BOARDING • DOORS CLOSE IN ${telemetry.boardingRemainingSec.toInt() + 1}s", AspectGreen, ObsidianBg)
            } else if (telemetry.distanceM < 15f && telemetry.speedKmh < 1f) {
                AlertPill("PF ${route.stations.first().platformNumber} READY • ADVANCE THROTTLE", SignageYellow, ObsidianBg)
            }
        }
    }
}

@Composable
private fun AlertPill(
    text: String,
    bgColor: Color,
    fgColor: Color = ChalkWhite,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor.copy(alpha = 0.94f))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp,
            color = fgColor,
        )
    }
}

@Composable
private fun ControlDeckPanel(
    route: RouteDefinition,
    telemetry: CabTelemetry,
    hornPressed: Boolean,
    onThrottleChange: (Int) -> Unit,
    onStepThrottle: (Int) -> Unit,
    onBrakeLeverChange: (BrakeLeverPosition) -> Unit,
    onDynamicBrakeChange: (Float) -> Unit,
    onToggleSanding: () -> Unit,
    onToggleWiper: () -> Unit,
    onToggleHeadlight: () -> Unit,
    onToggleDoors: () -> Unit,
    onHornPress: (Boolean) -> Unit,
    onTriggerAnnouncement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Instrument Cluster Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SignalAspectMiniBox(
                    aspect = telemetry.signalAspect,
                    distanceM = telemetry.signalDistanceM,
                    modifier = Modifier.fillMaxWidth(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CockpitPanel)
                        .border(1.dp, CockpitBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                ) {
                    Column {
                        Text(
                            text = route.loco.name.uppercase(),
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = SignalAmber,
                        )
                        Text(
                            text = "${telemetry.tractionAmps.toInt()} A",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (telemetry.tractionAmps < -10f) OheCyan else ChalkWhite,
                        )
                    }
                }
            }

            SpeedometerGauge(
                speedKmh = telemetry.speedKmh,
                speedLimitKmh = telemetry.currentSpeedLimitKmh,
                maxScaleKmh = if (route.loco.maxSpeedKmh > 135f) 180f else 150f,
                isOverspeeding = telemetry.isOverspeeding,
            )

            AirBrakePressurePanel(
                bpPressure = telemetry.bpPressure,
                bcPressure = telemetry.bcPressure,
                tractiveKn = telemetry.tractiveEffortKn,
                maxTractiveKn = route.loco.maxTractiveKn,
                modifier = Modifier.weight(1f),
            )
        }

        // Throttle 8-Notch Control
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CockpitPanel)
                .border(1.dp, CockpitBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "THROTTLE NOTCH",
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 12.sp,
                    color = SteelMuted,
                )
                Text(
                    text = if (telemetry.throttleNotch == 0) "IDLE (N0)" else "N${telemetry.throttleNotch} / 8",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (telemetry.throttleNotch > 0) AspectGreen else ChalkWhite,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(
                    onClick = { onStepThrottle(-1) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CockpitPanelElevated)
                        .testTag("throttle_down_button"),
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Decrease throttle notch", tint = ChalkWhite)
                }
                Slider(
                    value = telemetry.throttleNotch.toFloat(),
                    onValueChange = { onThrottleChange(it.toInt()) },
                    valueRange = 0f..8f,
                    steps = 7,
                    colors = SliderDefaults.colors(
                        thumbColor = AspectGreen,
                        activeTrackColor = AspectGreen,
                        inactiveTrackColor = CockpitBorder,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("throttle_slider"),
                )
                IconButton(
                    onClick = { onStepThrottle(1) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CockpitPanelElevated)
                        .testTag("throttle_up_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase throttle notch", tint = ChalkWhite)
                }
            }
        }

        // Twin-Pipe Auto Air Brake & Dynamic Brake Row
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "A-9 AUTO AIR BRAKE",
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 11.sp,
                    color = SteelMuted,
                )
                Text(
                    text = if (telemetry.dynamicBrakeLevel > 0.05f) "REGEN DB ${(telemetry.dynamicBrakeLevel * 100).toInt()}%" else "DB OFF",
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    color = if (telemetry.dynamicBrakeLevel > 0.05f) OheCyan else SteelMuted,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                BrakeLeverPosition.entries.forEach { pos ->
                    val selected = telemetry.brakeLever == pos
                    val bg = when {
                        selected && pos == BrakeLeverPosition.EMERGENCY -> RajdhaniCrimson
                        selected && pos == BrakeLeverPosition.RELEASE -> AspectGreen
                        selected -> SignalAmber
                        else -> CockpitPanel
                    }
                    val fg = when {
                        selected && pos == BrakeLeverPosition.EMERGENCY -> ChalkWhite
                        selected -> ObsidianBg
                        pos == BrakeLeverPosition.EMERGENCY -> RajdhaniCrimson
                        else -> ChalkWhite
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .border(1.dp, if (selected) bg else CockpitBorder, RoundedCornerShape(10.dp))
                            .clickable { onBrakeLeverChange(pos) }
                            .testTag("brake_lever_${pos.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = pos.label,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = fg,
                        )
                    }
                }

                // Dynamic Brake step button
                val dbActive = telemetry.dynamicBrakeLevel > 0.05f
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (dbActive) OheCyan else CockpitPanel)
                        .border(1.dp, if (dbActive) OheCyan else CockpitBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            val next = when {
                                telemetry.dynamicBrakeLevel < 0.25f -> 0.55f
                                telemetry.dynamicBrakeLevel < 0.85f -> 1.0f
                                else -> 0f
                            }
                            onDynamicBrakeChange(next)
                        }
                        .testTag("dynamic_brake_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (dbActive) "DB ${(telemetry.dynamicBrakeLevel * 100).toInt()}%" else "DYN",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (dbActive) ObsidianBg else OheCyan,
                    )
                }
            }
        }

        // Bottom Cab Utility Switchboard (Hold-to-blow Horn, Sand, Wiper, Beam, PA)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Hold-to-blow Dual-Tone Horn button
            Box(
                modifier = Modifier
                    .weight(1.55f)
                    .minimumInteractiveComponentSize()
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (hornPressed) SignageYellow else SignalAmber)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                onHornPress(true)
                                tryAwaitRelease()
                                onHornPress(false)
                            },
                        )
                    }
                    .testTag("horn_button"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = "Hold for dual tone air horn",
                        tint = ObsidianBg,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "HORN",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = ObsidianBg,
                    )
                }
            }

            CabToggleChip("SAND", Icons.Filled.Grain, telemetry.sandingActive, SignalAmber, onToggleSanding, Modifier.weight(1f), "sand_toggle")
            CabToggleChip("WIPER", Icons.Filled.WaterDrop, telemetry.wiperActive, OheCyan, onToggleWiper, Modifier.weight(1f), "wiper_toggle")
            CabToggleChip("BEAM", Icons.Filled.Highlight, telemetry.headlightHigh, SignageYellow, onToggleHeadlight, Modifier.weight(1f), "beam_toggle")
            CabToggleChip("PA", Icons.Filled.Campaign, false, AspectGreen, onTriggerAnnouncement, Modifier.weight(0.95f), "manual_pa_button")
        }
    }
}

@Composable
private fun CabToggleChip(
    label: String,
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String,
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) activeColor.copy(alpha = 0.22f) else CockpitPanel)
            .border(1.dp, if (active) activeColor else CockpitBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) activeColor else SteelMuted,
            modifier = Modifier.size(17.dp),
        )
        Text(
            text = label,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = if (active) activeColor else ChalkWhite,
        )
    }
}

@Composable
private fun RouteProgressSheetContent(
    route: RouteDefinition,
    telemetry: CabTelemetry,
    onResume: () -> Unit,
    onExitRun: () -> Unit,
) {
    val progress = (telemetry.distanceM / route.totalDistanceM).coerceIn(0f, 1f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "${route.trainNumber} • ${route.trainName}",
            style = MaterialTheme.typography.headlineMedium,
            color = SignalAmber,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("CORRIDOR PROGRESS", style = MaterialTheme.typography.labelLarge, color = SteelMuted)
                Text("${(progress * 100).toInt()}%", fontFamily = MonoFontFamily, color = ChalkWhite)
            }
            LinearProgressIndicator(
                progress = { progress },
                color = SignalAmber,
                trackColor = CockpitBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            route.stations.forEach { st ->
                val result = telemetry.stopResults.firstOrNull { it.station.index == st.index }
                val isNext = telemetry.nextStation?.index == st.index
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isNext) CockpitPanelElevated else CockpitPanel)
                        .border(1.dp, if (isNext) SignalAmber else CockpitBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "${st.name} (${st.code})",
                            fontWeight = FontWeight.SemiBold,
                            color = ChalkWhite,
                        )
                        Text(
                            text = "Platform ${st.platformNumber} • ${(st.distanceM / route.totalDistanceM * route.displayTotalKm).toInt()} km mark",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = SteelMuted,
                        )
                    }
                    Text(
                        text = when {
                            result != null -> result.accuracyLabel
                            st.index == 0 -> "ORIGIN"
                            isNext -> "${telemetry.distanceToNextStationM.toInt().coerceAtLeast(0)}m"
                            else -> "UPCOMING"
                        },
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = when {
                            result != null -> AspectGreen
                            isNext -> SignalAmber
                            else -> SteelMuted
                        },
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onExitRun,
                border = BorderStroke(1.dp, RajdhaniCrimson),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RajdhaniCrimson),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("sheet_exit_run_button"),
            ) {
                Text("END RUN", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onResume,
                colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = ObsidianBg),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("sheet_resume_run_button"),
            ) {
                Text("RESUME CAB", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}
