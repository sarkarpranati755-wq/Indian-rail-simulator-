package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AnnouncementEngine
import com.example.audio.AnnouncementScripts
import com.example.audio.RailAudioEngine
import com.example.data.AnnouncementEvent
import com.example.data.AnnouncementLanguage
import com.example.data.BrakeLeverPosition
import com.example.data.CareerStats
import com.example.data.PreferencesRepository
import com.example.data.RailRoutesCatalog
import com.example.data.RouteDefinition
import com.example.data.RunSummary
import com.example.data.StationStop
import com.example.data.WeatherCondition
import com.example.engine.CabTelemetry
import com.example.engine.TrainPhysicsEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object DispatchHub : AppScreen
    data object CabSimulator : AppScreen
    data object StationPaBoard : AppScreen
    data class JourneyDebrief(val summary: RunSummary) : AppScreen
}

class RailSimulatorViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    val announcementEngine = AnnouncementEngine(application)
    val audioEngine = RailAudioEngine()

    val careerStats: StateFlow<CareerStats> = prefsRepo.careerStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CareerStats())

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.DispatchHub)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _selectedRoute = MutableStateFlow(RailRoutesCatalog.routes.first())
    val selectedRoute: StateFlow<RouteDefinition> = _selectedRoute.asStateFlow()

    private val _selectedWeather = MutableStateFlow(WeatherCondition.MONSOON)
    val selectedWeather: StateFlow<WeatherCondition> = _selectedWeather.asStateFlow()

    private val _telemetry = MutableStateFlow(CabTelemetry())
    val telemetry: StateFlow<CabTelemetry> = _telemetry.asStateFlow()

    private val _hornPressed = MutableStateFlow(false)
    val hornPressed: StateFlow<Boolean> = _hornPressed.asStateFlow()

    private val _paused = MutableStateFlow(false)
    val paused: StateFlow<Boolean> = _paused.asStateFlow()

    private val _showRouteSheet = MutableStateFlow(false)
    val showRouteSheet: StateFlow<Boolean> = _showRouteSheet.asStateFlow()

    val activeAnnouncement: StateFlow<AnnouncementEvent?> = announcementEngine.activeAnnouncement
    val isSpeaking: StateFlow<Boolean> = announcementEngine.isSpeaking

    private var physicsEngine: TrainPhysicsEngine? = null
    private var simLoopJob: Job? = null
    private var hasPlayedDepartureBell = false

    init {
        viewModelScope.launch {
            prefsRepo.careerStats.collect { stats ->
                announcementEngine.updateSettings(stats.preferredLanguage, stats.paVolume, stats.audioMuted)
                audioEngine.updateSettings(stats.sfxVolume, stats.audioMuted)
            }
        }
    }

    fun selectRoute(route: RouteDefinition) {
        _selectedRoute.value = route
        _selectedWeather.value = route.defaultWeather
    }

    fun selectWeather(weather: WeatherCondition) {
        _selectedWeather.value = weather
        viewModelScope.launch { prefsRepo.setWeather(weather) }
    }

    fun selectLanguage(language: AnnouncementLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun toggleMute() {
        val next = !careerStats.value.audioMuted
        viewModelScope.launch { prefsRepo.setAudioMuted(next) }
    }

    fun setVolumes(sfx: Float, pa: Float) {
        viewModelScope.launch { prefsRepo.setVolumes(sfx, pa) }
    }

    fun openPaBoard() {
        _screen.value = AppScreen.StationPaBoard
    }

    fun returnToHub() {
        stopSimulation()
        _showRouteSheet.value = false
        _paused.value = false
        _screen.value = AppScreen.DispatchHub
    }

    fun startRun(route: RouteDefinition = _selectedRoute.value) {
        _selectedRoute.value = route
        stopSimulation()
        val engine = TrainPhysicsEngine(route, _selectedWeather.value)
        physicsEngine = engine
        hasPlayedDepartureBell = false
        _telemetry.value = engine.current()
        _paused.value = false
        _showRouteSheet.value = false
        _screen.value = AppScreen.CabSimulator

        audioEngine.startRailClackLoop()
        announcementEngine.announce(AnnouncementScripts.welcome(route))

        simLoopJob = viewModelScope.launch {
            var lastNs = System.nanoTime()
            while (isActive) {
                val nowNs = System.nanoTime()
                val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0.008f, 0.05f)
                lastNs = nowNs

                if (!_paused.value) {
                    val tick = engine.step(dt)
                    _telemetry.value = tick.telemetry
                    audioEngine.updateSpeed(tick.telemetry.speedKmh)

                    if (tick.bpDropEvent > 0f) {
                        audioEngine.playAirBrakeHiss(intensity = tick.bpDropEvent.coerceIn(0.3f, 1.3f), isRelease = false)
                    } else if (tick.bpReleaseEvent) {
                        audioEngine.playAirBrakeHiss(intensity = 0.65f, isRelease = true)
                    }

                    tick.approachedStation?.let { st ->
                        announcementEngine.announce(AnnouncementScripts.approaching(route, st))
                    }
                    tick.arrivedStation?.let { st ->
                        announcementEngine.announce(AnnouncementScripts.platformArrival(route, st))
                    }
                    tick.cautionEnteredLabel?.let { label ->
                        announcementEngine.announce(
                            AnnouncementScripts.cautionOrder(
                                route,
                                label,
                                tick.telemetry.currentSpeedLimitKmh.toInt(),
                            )
                        )
                    }

                    tick.finishedSummary?.let { summary ->
                        stopSimulation()
                        viewModelScope.launch { prefsRepo.recordRun(summary) }
                        delay(1200)
                        _screen.value = AppScreen.JourneyDebrief(summary)
                        return@launch
                    }
                }
                delay(16L) // ~60 Hz simulation step
            }
        }
    }

    fun setThrottle(notch: Int) {
        val engine = physicsEngine ?: return
        val prevNotch = engine.current().throttleNotch
        engine.setThrottle(notch)
        _telemetry.value = engine.current()
        if (!hasPlayedDepartureBell && prevNotch == 0 && notch > 0 && engine.current().distanceM < 25f) {
            hasPlayedDepartureBell = true
            audioEngine.playGuardWhistle()
            announcementEngine.announce(AnnouncementScripts.departure(_selectedRoute.value, _selectedRoute.value.stations.first()))
        }
    }

    fun stepThrottle(delta: Int) {
        val current = physicsEngine?.current()?.throttleNotch ?: return
        setThrottle(current + delta)
    }

    fun setBrakeLever(position: BrakeLeverPosition) {
        physicsEngine?.let {
            it.setBrakeLever(position)
            _telemetry.value = it.current()
        }
    }

    fun setDynamicBrake(level: Float) {
        physicsEngine?.let {
            it.setDynamicBrake(level)
            _telemetry.value = it.current()
        }
    }

    fun toggleSanding() {
        physicsEngine?.let {
            it.toggleSanding()
            _telemetry.value = it.current()
        }
    }

    fun toggleWiper() {
        physicsEngine?.let {
            it.toggleWiper()
            _telemetry.value = it.current()
        }
    }

    fun toggleHeadlight() {
        physicsEngine?.let {
            it.toggleHeadlight()
            _telemetry.value = it.current()
        }
    }

    fun toggleDoors() {
        physicsEngine?.let {
            it.setDoorsOpen(!it.current().doorsOpen)
            _telemetry.value = it.current()
        }
    }

    fun onHornPress(pressed: Boolean) {
        _hornPressed.value = pressed
        if (pressed) audioEngine.startHorn() else audioEngine.stopHorn()
    }

    fun triggerManualAnnouncement() {
        val route = _selectedRoute.value
        val state = _telemetry.value
        val next = state.nextStation
        val event = when {
            state.distanceM < 25f -> AnnouncementScripts.welcome(route)
            state.atStation && next != null -> AnnouncementScripts.platformArrival(route, next)
            next != null -> AnnouncementScripts.approaching(route, next)
            else -> AnnouncementScripts.welcome(route)
        }
        announcementEngine.announce(event)
    }

    fun previewStationAnnouncement(
        route: RouteDefinition,
        station: StationStop,
        kind: String,
    ) {
        val event = when (kind) {
            "DEPART" -> AnnouncementScripts.departure(route, station)
            "APPROACH" -> AnnouncementScripts.approaching(route, station)
            else -> AnnouncementScripts.platformArrival(route, station)
        }
        announcementEngine.announce(event)
    }

    fun triggerGuardWhistle() {
        audioEngine.playGuardWhistle()
    }

    fun toggleRouteSheet(show: Boolean) {
        _showRouteSheet.value = show
        _paused.value = show
    }

    private fun stopSimulation() {
        simLoopJob?.cancel()
        simLoopJob = null
        audioEngine.stopHorn()
        audioEngine.stopRailClackLoop()
    }

    override fun onCleared() {
        super.onCleared()
        stopSimulation()
        audioEngine.release()
        announcementEngine.release()
    }
}
