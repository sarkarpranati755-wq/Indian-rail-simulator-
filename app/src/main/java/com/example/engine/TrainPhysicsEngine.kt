package com.example.engine

import com.example.data.BrakeLeverPosition
import com.example.data.GradientSegment
import com.example.data.RouteDefinition
import com.example.data.RunSummary
import com.example.data.SignalAspect
import com.example.data.SpeedLimitSegment
import com.example.data.StationStop
import com.example.data.StopResult
import com.example.data.TerrainFeature
import com.example.data.WeatherCondition
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class CabTelemetry(
    val distanceM: Float = 0f,
    val speedMs: Float = 0f,
    val speedKmh: Float = 0f,
    val accelerationMs2: Float = 0f,
    val throttleNotch: Int = 0,               // 0..8
    val effectiveNotch: Float = 0f,           // Spool-lagged power output
    val brakeLever: BrakeLeverPosition = BrakeLeverPosition.RELEASE,
    val dynamicBrakeLevel: Float = 0f,        // 0f..1f
    val bpPressure: Float = 5.0f,             // Brake Pipe kg/cm² (nominal 5.0)
    val bcPressure: Float = 0.0f,             // Brake Cylinder kg/cm² (0..4.4)
    val tractiveEffortKn: Float = 0f,         // +ve motoring, -ve dynamic braking
    val tractionAmps: Float = 0f,
    val currentGradientPct: Float = 0f,
    val currentGradientLabel: String = "LEVEL",
    val currentSpeedLimitKmh: Float = 110f,
    val speedLimitLabel: String? = null,
    val terrainFeature: TerrainFeature = TerrainFeature.PLAINS,
    val signalAspect: SignalAspect = SignalAspect.GREEN,
    val signalDistanceM: Float = 600f,
    val nextStation: StationStop? = null,
    val distanceToNextStationM: Float = 0f,
    val atStation: Boolean = false,
    val doorsOpen: Boolean = false,
    val boardingRemainingSec: Float = 0f,
    val isWheelSlipping: Boolean = false,
    val sandingActive: Boolean = false,
    val wiperActive: Boolean = false,
    val headlightHigh: Boolean = true,
    val isOverspeeding: Boolean = false,
    val isEmergencyActive: Boolean = false,
    val elapsedTimeSec: Float = 0f,
    val maxSpeedKmh: Float = 0f,
    val smoothnessPenalty: Float = 0f,
    val overspeedCount: Int = 0,
    val spadCount: Int = 0,
    val journeyFinished: Boolean = false,
    val stopResults: List<StopResult> = emptyList(),
)

data class PhysicsTickResult(
    val telemetry: CabTelemetry,
    val bpDropEvent: Float = 0f,          // >0 when venting air brake
    val bpReleaseEvent: Boolean = false,
    val approachedStation: StationStop? = null,
    val arrivedStation: StationStop? = null,
    val cautionEnteredLabel: String? = null,
    val finishedSummary: RunSummary? = null,
)

class TrainPhysicsEngine(
    val route: RouteDefinition,
    val weather: WeatherCondition,
) {
    private var state = CabTelemetry(
        currentGradientLabel = gradientAt(0f).ratioLabel,
        currentGradientPct = gradientAt(0f).percent,
        currentSpeedLimitKmh = speedLimitAt(0f).limitKmh,
        speedLimitLabel = speedLimitAt(0f).label,
        terrainFeature = terrainAt(0f),
        nextStation = route.stations.getOrNull(1),
        distanceToNextStationM = route.stations.getOrNull(1)?.distanceM ?: 0f,
        atStation = true,
        doorsOpen = false,
        wiperActive = weather == WeatherCondition.MONSOON,
    )

    private var nextStationIdx = 1
    private val announcedApproach = mutableSetOf<Int>()
    private val announcedCaution = mutableSetOf<Float>()
    private var wasOverspeeding = false
    private var speedSumKmh = 0f
    private var speedSamples = 0
    private var lastBrakeLever = BrakeLeverPosition.RELEASE
    private var stoppedAtPlatformSec = 0f
    private var lastSpadStationIdx = -1
    private var wheelSlipTimer = 0f
    private var prevAccel = 0f

    fun current(): CabTelemetry = state

    fun setThrottle(notch: Int) {
        val clamped = notch.coerceIn(0, 8)
        state = state.copy(
            throttleNotch = clamped,
            // Opening throttle disengages dynamic brake for clean prototype behavior
            dynamicBrakeLevel = if (clamped > 0) 0f else state.dynamicBrakeLevel,
        )
    }

    fun setBrakeLever(position: BrakeLeverPosition) {
        state = state.copy(
            brakeLever = position,
            isEmergencyActive = position == BrakeLeverPosition.EMERGENCY,
            throttleNotch = if (position == BrakeLeverPosition.EMERGENCY) 0 else state.throttleNotch,
        )
    }

    fun setDynamicBrake(level: Float) {
        val clamped = level.coerceIn(0f, 1f)
        state = state.copy(
            dynamicBrakeLevel = clamped,
            throttleNotch = if (clamped > 0.05f) 0 else state.throttleNotch,
        )
    }

    fun toggleSanding() {
        state = state.copy(sandingActive = !state.sandingActive)
    }

    fun toggleWiper() {
        state = state.copy(wiperActive = !state.wiperActive)
    }

    fun toggleHeadlight() {
        state = state.copy(headlightHigh = !state.headlightHigh)
    }

    fun setDoorsOpen(open: Boolean) {
        if (state.speedKmh < 1.0f) {
            state = state.copy(doorsOpen = open)
        }
    }

    fun step(rawDt: Float): PhysicsTickResult {
        if (state.journeyFinished) return PhysicsTickResult(state)
        val dt = rawDt.coerceIn(0.001f, 0.08f)

        val loco = route.loco
        var bpDropEvent = 0f
        var bpReleaseEvent = false
        var approachedStation: StationStop? = null
        var arrivedStation: StationStop? = null
        var cautionEnteredLabel: String? = null

        // 1. Air brake pneumatic simulation (BP vents rapidly, recharges slowly from feed pipe)
        val targetBp = state.brakeLever.targetBpKgCm2
        val targetBc = state.brakeLever.targetBcKgCm2
        val bpRate = when {
            state.brakeLever == BrakeLeverPosition.EMERGENCY -> 3.6f
            targetBp < state.bpPressure -> 1.15f // venting
            else -> 0.58f                        // recharging from 6.0 kg/cm² feed pipe
        }
        val prevBp = state.bpPressure
        val newBp = moveToward(state.bpPressure, targetBp, bpRate * dt)
        val bcRate = if (targetBc > state.bcPressure) {
            if (state.brakeLever == BrakeLeverPosition.EMERGENCY) 2.8f else 0.95f
        } else {
            0.70f
        }
        val newBc = moveToward(state.bcPressure, targetBc, bcRate * dt)

        if (state.brakeLever != lastBrakeLever) {
            if (state.brakeLever.ordinal > lastBrakeLever.ordinal) {
                bpDropEvent = max(0.3f, prevBp - targetBp)
            } else if (state.brakeLever == BrakeLeverPosition.RELEASE) {
                bpReleaseEvent = true
            }
            lastBrakeLever = state.brakeLever
        }

        // 2. Motor / turbo spool lag (realistic feel)
        val spoolRate = if (state.throttleNotch > state.effectiveNotch) 2.5f else 3.4f
        val newEffNotch = moveToward(state.effectiveNotch, state.throttleNotch.toFloat(), spoolRate * dt)

        // 3. Adhesion & wheel slip physics
        val baseAdhesion = weather.dryAdhesion + if (state.sandingActive) 0.14f else 0f
        val drivenWeightKn = (if (loco.coachCount == 0) loco.locoMassTonnes else loco.locoMassTonnes) * 9.81f
        val maxAdhesionKn = drivenWeightKn * baseAdhesion * 1.15f

        // 4. Tractive Effort (hyperbolic power curve + starting cap)
        val v = max(0f, state.speedMs)
        val notchFrac = (newEffNotch / 8f).coerceIn(0f, 1f)
        val availablePowerWatts = loco.powerKw * 1000f * notchFrac
        val rawTractiveKn = if (state.doorsOpen) {
            0f
        } else if (v < 2.0f) {
            loco.maxTractiveKn * notchFrac
        } else {
            min(loco.maxTractiveKn * notchFrac, (availablePowerWatts * 0.88f / v) / 1000f)
        }

        // Detect wheel slip if demanding excessive force on wet rail
        val slipping = rawTractiveKn > maxAdhesionKn && notchFrac > 0.45f && v < 18f && !state.doorsOpen
        wheelSlipTimer = if (slipping) min(2f, wheelSlipTimer + dt) else max(0f, wheelSlipTimer - dt * 2f)
        val effectiveTractiveKn = if (slipping) maxAdhesionKn * 0.78f else rawTractiveKn

        // 5. Dynamic brake (regenerative / rheostatic — effective above ~12 km/h)
        val dynEffectiveness = ((state.speedKmh - 8f) / 22f).coerceIn(0f, 1f)
        val dynBrakeKn = loco.maxDynamicBrakeKn * state.dynamicBrakeLevel * dynEffectiveness

        // 6. Air brake force proportional to Brake Cylinder (BC) pressure
        val airBrakeKn = (newBc / 4.4f) * loco.maxServiceBrakeKn * (if (state.isEmergencyActive) 1.35f else 1.0f)

        // 7. Davis rolling + aerodynamic resistance (scaled for Indian broad-gauge consist)
        val massTonnes = loco.totalMassTonnes
        val rollingResKn = (0.0115f * massTonnes) + (0.00028f * massTonnes * state.speedKmh) +
            (0.000011f * massTonnes * state.speedKmh * state.speedKmh)

        // 8. Gradient resistance force: F = m * g * sin(theta)
        val gradSeg = gradientAt(state.distanceM)
        val sinTheta = sin(Math.atan((gradSeg.percent / 100f).toDouble())).toFloat()
        val gradForceKn = (loco.totalMassKg * 9.81f * sinTheta) / 1000f

        // 9. Net Force & Acceleration (simulation physics scaled gently for engaging mobile pacing)
        val totalBrakeAndResKn = airBrakeKn + dynBrakeKn + rollingResKn + gradForceKn
        val netForceKn = effectiveTractiveKn - totalBrakeAndResKn

        // Apply calibrated pacing scale (1.95x) so multi-station routes feel weighty yet responsive
        val rawAccelMs2 = ((netForceKn * 1000f) / loco.totalMassKg) * 1.95f
        val newSpeedMs = if (v <= 0.02f && netForceKn <= 0f) {
            0f
        } else {
            max(0f, v + rawAccelMs2 * dt)
        }
        val actualAccelMs2 = (newSpeedMs - v) / dt
        val newSpeedKmh = newSpeedMs * 3.6f
        val newDistanceM = (state.distanceM + newSpeedMs * dt).coerceAtMost(route.totalDistanceM + 60f)

        // Smoothness penalty tracks sudden harsh jerks
        val jerk = abs(actualAccelMs2 - prevAccel) / dt
        prevAccel = actualAccelMs2
        var smoothnessPenalty = state.smoothnessPenalty
        if (jerk > 2.8f && newSpeedKmh > 5f) {
            smoothnessPenalty += (jerk - 2.8f) * dt * 1.8f
        }
        if (state.isEmergencyActive && state.speedKmh > 35f) {
            smoothnessPenalty += dt * 4.5f
        }

        // 10. Speed limit & caution orders
        val limitSeg = speedLimitAt(newDistanceM)
        val isOverspeed = newSpeedKmh > limitSeg.limitKmh + 4f
        var overspeedCount = state.overspeedCount
        if (isOverspeed && !wasOverspeeding) {
            overspeedCount += 1
        }
        wasOverspeeding = isOverspeed
        if (isOverspeed) {
            smoothnessPenalty += dt * 3.2f
        }
        if (limitSeg.label != null && limitSeg.startM > 100f &&
            newDistanceM >= limitSeg.startM - 160f && newDistanceM < limitSeg.startM + 40f &&
            announcedCaution.add(limitSeg.startM)
        ) {
            cautionEnteredLabel = limitSeg.label
        }

        // 11. Signal aspects & next station logic
        val targetStation = route.stations.getOrNull(nextStationIdx)
        val distToNext = if (targetStation != null) targetStation.distanceM - newDistanceM else 0f

        val (signalAspect, signalDist) = computeSignal(targetStation, distToNext, limitSeg.limitKmh)

        // SPAD check (passing terminus/red stopping board at speed > 8 km/h by > 25m)
        var spadCount = state.spadCount
        if (targetStation != null && distToNext < -28f && newSpeedKmh > 8f && lastSpadStationIdx != nextStationIdx) {
            spadCount += 1
            lastSpadStationIdx = nextStationIdx
        }

        // Trigger approaching PA announcement ~480m before station
        if (targetStation != null && distToNext in 320f..520f &&
            announcedApproach.add(targetStation.index)
        ) {
            approachedStation = targetStation
        }

        // 12. Station arrival / boarding dwell / stop scoring
        var atStation = newDistanceM < 12f
        var doorsOpen = state.doorsOpen
        var boardingRemaining = state.boardingRemainingSec
        val stopResults = state.stopResults.toMutableList()
        var journeyFinished = false
        var finishedSummary: RunSummary? = null

        if (targetStation != null) {
            val nearPlatform = distToNext in -55f..65f
            if (nearPlatform) atStation = true

            if (nearPlatform && newSpeedKmh < 0.8f) {
                stoppedAtPlatformSec += dt
                if (stoppedAtPlatformSec >= 0.6f && stopResults.none { it.station.index == targetStation.index }) {
                    val err = -distToNext // +ve means overshot marker, -ve means stopped short
                    val absErr = abs(err)
                    val delay = (state.elapsedTimeSec - targetStation.scheduledTimeSec).toInt()
                    val (label, pts) = when {
                        absErr <= 8f -> "PERFECT" to 100
                        absErr <= 22f -> "EXCELLENT" to 88
                        absErr <= 40f -> "GOOD" to 72
                        else -> "FAIR" to 55
                    }
                    stopResults.add(
                        StopResult(
                            station = targetStation,
                            errorMeters = err,
                            arrivalTimeSec = state.elapsedTimeSec.toInt(),
                            delaySec = delay,
                            accuracyLabel = label,
                            score = pts,
                        )
                    )
                    arrivedStation = targetStation
                    doorsOpen = true
                    boardingRemaining = targetStation.dwellSeconds.toFloat()
                    stoppedAtPlatformSec = 0f

                    if (targetStation.isTerminus) {
                        journeyFinished = true
                        finishedSummary = buildSummary(
                            stopResults = stopResults,
                            elapsed = state.elapsedTimeSec + dt,
                            distanceM = newDistanceM,
                            maxSpd = max(state.maxSpeedKmh, newSpeedKmh),
                            overspeeds = overspeedCount,
                            spads = spadCount,
                            smoothnessPenalty = smoothnessPenalty,
                        )
                    }
                }
            } else if (distToNext < -60f && !targetStation.isTerminus) {
                // Missed station without stopping
                stopResults.add(
                    StopResult(
                        station = targetStation,
                        errorMeters = -distToNext,
                        arrivalTimeSec = state.elapsedTimeSec.toInt(),
                        delaySec = (state.elapsedTimeSec - targetStation.scheduledTimeSec).toInt(),
                        accuracyLabel = "MISSED",
                        score = 0,
                    )
                )
                nextStationIdx++
                stoppedAtPlatformSec = 0f
            } else if (!nearPlatform) {
                stoppedAtPlatformSec = 0f
            }

            if (doorsOpen && boardingRemaining > 0f && !journeyFinished) {
                boardingRemaining = max(0f, boardingRemaining - dt)
                if (boardingRemaining <= 0f) {
                    doorsOpen = false
                    if (stopResults.any { it.station.index == targetStation.index } && !targetStation.isTerminus) {
                        nextStationIdx++
                    }
                }
            }
        }

        // Track stats
        if (newSpeedKmh > 1f) {
            speedSumKmh += newSpeedKmh
            speedSamples++
        }
        val newElapsed = state.elapsedTimeSec + dt
        val newMaxSpeed = max(state.maxSpeedKmh, newSpeedKmh)
        val displayTractive = if (dynBrakeKn > 1f) -dynBrakeKn else effectiveTractiveKn
        val amps = (displayTractive / max(1f, loco.maxTractiveKn)) * 880f

        state = state.copy(
            distanceM = newDistanceM,
            speedMs = newSpeedMs,
            speedKmh = newSpeedKmh,
            accelerationMs2 = actualAccelMs2,
            effectiveNotch = newEffNotch,
            bpPressure = newBp,
            bcPressure = newBc,
            tractiveEffortKn = displayTractive,
            tractionAmps = amps,
            currentGradientPct = gradSeg.percent,
            currentGradientLabel = gradSeg.ratioLabel,
            currentSpeedLimitKmh = limitSeg.limitKmh,
            speedLimitLabel = limitSeg.label,
            terrainFeature = terrainAt(newDistanceM),
            signalAspect = signalAspect,
            signalDistanceM = signalDist,
            nextStation = route.stations.getOrNull(nextStationIdx),
            distanceToNextStationM = route.stations.getOrNull(nextStationIdx)?.let { it.distanceM - newDistanceM } ?: 0f,
            atStation = atStation,
            doorsOpen = doorsOpen,
            boardingRemainingSec = boardingRemaining,
            isWheelSlipping = slipping,
            isOverspeeding = isOverspeed,
            elapsedTimeSec = newElapsed,
            maxSpeedKmh = newMaxSpeed,
            smoothnessPenalty = smoothnessPenalty,
            overspeedCount = overspeedCount,
            spadCount = spadCount,
            journeyFinished = journeyFinished,
            stopResults = stopResults,
        )

        return PhysicsTickResult(
            telemetry = state,
            bpDropEvent = bpDropEvent,
            bpReleaseEvent = bpReleaseEvent,
            approachedStation = approachedStation,
            arrivedStation = arrivedStation,
            cautionEnteredLabel = cautionEnteredLabel,
            finishedSummary = finishedSummary,
        )
    }

    private fun computeSignal(
        nextStation: StationStop?,
        distToNext: Float,
        speedLimitKmh: Float,
    ): Pair<SignalAspect, Float> {
        if (nextStation == null) return SignalAspect.RED to 20f
        return when {
            distToNext <= 220f -> SignalAspect.RED to max(0f, distToNext)
            distToNext <= 480f -> SignalAspect.YELLOW to (distToNext - 220f)
            distToNext <= 780f || speedLimitKmh <= 70f -> SignalAspect.DOUBLE_YELLOW to (distToNext - 480f).coerceAtLeast(40f)
            else -> SignalAspect.GREEN to ((distToNext - 200f) % 500f).coerceAtLeast(80f)
        }
    }

    private fun gradientAt(distanceM: Float): GradientSegment =
        route.gradients.firstOrNull { distanceM >= it.startM && distanceM < it.endM }
            ?: route.gradients.last()

    private fun speedLimitAt(distanceM: Float): SpeedLimitSegment =
        route.speedLimits.firstOrNull { distanceM >= it.startM && distanceM < it.endM }
            ?: route.speedLimits.last()

    private fun terrainAt(distanceM: Float): TerrainFeature =
        route.terrain.firstOrNull { distanceM >= it.startM && distanceM < it.endM }?.feature
            ?: TerrainFeature.PLAINS

    private fun moveToward(current: Float, target: Float, maxDelta: Float): Float {
        return when {
            current < target -> min(target, current + maxDelta)
            current > target -> max(target, current - maxDelta)
            else -> target
        }
    }

    private fun buildSummary(
        stopResults: List<StopResult>,
        elapsed: Float,
        distanceM: Float,
        maxSpd: Float,
        overspeeds: Int,
        spads: Int,
        smoothnessPenalty: Float,
    ): RunSummary {
        val avgStopScore = if (stopResults.isNotEmpty()) {
            stopResults.map { it.score }.average().toInt()
        } else 75
        val smoothness = (100f - smoothnessPenalty).toInt().coerceIn(20, 100)
        val penalty = (overspeeds * 6) + (spads * 18)
        val overall = ((avgStopScore * 0.65f) + (smoothness * 0.35f) - penalty).toInt().coerceIn(0, 100)
        val grade = when {
            overall >= 92 -> "A+"
            overall >= 82 -> "A"
            overall >= 70 -> "B"
            overall >= 55 -> "C"
            else -> "D"
        }
        val avgSpeed = if (speedSamples > 0) speedSumKmh / speedSamples else 0f
        val scaledKm = (distanceM / route.totalDistanceM) * route.displayTotalKm
        return RunSummary(
            route = route,
            grade = grade,
            overallScore = overall,
            distanceDrivenKm = scaledKm.coerceAtLeast(0f),
            elapsedSeconds = elapsed.toInt(),
            maxSpeedKmh = maxSpd,
            averageSpeedKmh = avgSpeed,
            smoothnessScore = smoothness,
            overspeedCount = overspeeds,
            spadCount = spads,
            stopResults = stopResults,
        )
    }
}
