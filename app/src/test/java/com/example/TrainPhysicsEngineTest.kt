package com.example

import com.example.data.BrakeLeverPosition
import com.example.data.RailRoutesCatalog
import com.example.data.WeatherCondition
import com.example.engine.TrainPhysicsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainPhysicsEngineTest {

    @Test
    fun throttleAcceleratesAndAirBrakeStopsTrain() {
        val route = RailRoutesCatalog.getRoute("western_rajdhani")
        val engine = TrainPhysicsEngine(route, WeatherCondition.CLEAR)

        engine.setThrottle(8)
        repeat(240) {
            engine.step(0.05f)
        }
        val accelerating = engine.current()
        assertTrue("Train should accelerate smoothly under N8 throttle, speed=${accelerating.speedKmh}", accelerating.speedKmh > 22f)
        assertTrue("Distance should advance, got ${accelerating.distanceM}", accelerating.distanceM > 30f)

        engine.setThrottle(0)
        engine.setBrakeLever(BrakeLeverPosition.FULL)
        repeat(300) {
            engine.step(0.05f)
        }
        val braked = engine.current()
        assertTrue("Brake pipe should vent near 3.5 kg/cm2, got ${braked.bpPressure}", braked.bpPressure <= 3.65f)
        assertTrue("Brake cylinder should charge, got ${braked.bcPressure}", braked.bcPressure >= 3.2f)
        assertTrue("Train should slow down significantly, speed=${braked.speedKmh}", braked.speedKmh < accelerating.speedKmh)
    }

    @Test
    fun monsoonAdhesionTriggersWheelSlipOnHighNotch() {
        val route = RailRoutesCatalog.getRoute("bhor_ghat")
        val engine = TrainPhysicsEngine(route, WeatherCondition.MONSOON)

        engine.setThrottle(8)
        var sawSlip = false
        repeat(80) {
            val res = engine.step(0.05f)
            if (res.telemetry.isWheelSlipping) sawSlip = true
        }
        assertTrue("Expected wheel slip in monsoon at full starting notch", sawSlip)

        engine.toggleSanding()
        engine.step(0.05f)
        assertEquals(true, engine.current().sandingActive)
    }
}
