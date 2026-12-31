package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppScreen
import com.example.ui.RailSimulatorViewModel
import com.example.ui.screens.CabSimulatorScreen
import com.example.ui.screens.DispatchHubScreen
import com.example.ui.screens.JourneyDebriefScreen
import com.example.ui.screens.StationPaBoardScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: RailSimulatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            MyApplicationTheme {
                RailBharatApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun RailBharatApp(viewModel: RailSimulatorViewModel) {
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val selectedRoute by viewModel.selectedRoute.collectAsStateWithLifecycle()
    val selectedWeather by viewModel.selectedWeather.collectAsStateWithLifecycle()
    val careerStats by viewModel.careerStats.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val announcement by viewModel.activeAnnouncement.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val hornPressed by viewModel.hornPressed.collectAsStateWithLifecycle()
    val showRouteSheet by viewModel.showRouteSheet.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    when (val current = screen) {
        AppScreen.DispatchHub -> DispatchHubScreen(
            selectedRoute = selectedRoute,
            selectedWeather = selectedWeather,
            careerStats = careerStats,
            onSelectRoute = viewModel::selectRoute,
            onSelectWeather = viewModel::selectWeather,
            onSelectLanguage = viewModel::selectLanguage,
            onStartRun = { viewModel.startRun(selectedRoute) },
            onOpenPaBoard = viewModel::openPaBoard,
        )

        AppScreen.CabSimulator -> CabSimulatorScreen(
            route = selectedRoute,
            weather = selectedWeather,
            telemetry = telemetry,
            announcement = announcement,
            isSpeaking = isSpeaking,
            hornPressed = hornPressed,
            audioMuted = careerStats.audioMuted,
            showRouteSheet = showRouteSheet,
            onThrottleChange = viewModel::setThrottle,
            onStepThrottle = viewModel::stepThrottle,
            onBrakeLeverChange = viewModel::setBrakeLever,
            onDynamicBrakeChange = viewModel::setDynamicBrake,
            onToggleSanding = viewModel::toggleSanding,
            onToggleWiper = viewModel::toggleWiper,
            onToggleHeadlight = viewModel::toggleHeadlight,
            onToggleDoors = viewModel::toggleDoors,
            onHornPress = viewModel::onHornPress,
            onTriggerAnnouncement = viewModel::triggerManualAnnouncement,
            onToggleMute = viewModel::toggleMute,
            onToggleRouteSheet = viewModel::toggleRouteSheet,
            onExitToHub = viewModel::returnToHub,
        )

        AppScreen.StationPaBoard -> StationPaBoardScreen(
            careerStats = careerStats,
            activeAnnouncement = announcement,
            isSpeaking = isSpeaking,
            onSelectLanguage = viewModel::selectLanguage,
            onVolumesChange = viewModel::setVolumes,
            onToggleMute = viewModel::toggleMute,
            onPlayStationAnnouncement = viewModel::previewStationAnnouncement,
            onPlayGuardWhistle = viewModel::triggerGuardWhistle,
            onPlayHornSample = {
                viewModel.onHornPress(true)
                scope.launch {
                    delay(850)
                    viewModel.onHornPress(false)
                }
            },
            onBack = viewModel::returnToHub,
        )

        is AppScreen.JourneyDebrief -> JourneyDebriefScreen(
            summary = current.summary,
            onDriveAgain = { viewModel.startRun(current.summary.route) },
            onReturnHub = viewModel::returnToHub,
        )
    }
}
