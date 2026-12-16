package com.lpnu.smartlamp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class ModelsTest {
    @Test
    fun predictionArgmax() {
        val p = ActivityPrediction.from(floatArrayOf(0.1f, 0.2f, 0.65f, 0.05f), 1)
        assertEquals(ActivityState.RUNNING, p.state)
        assertEquals(0.65f, p.confidence, 1e-6f)
        assertEquals(ActivityState.REST, ActivityState.fromIndex(42))
    }

    @Test(expected = IllegalArgumentException::class)
    fun emptyModelOutputRejected() {
        ActivityPrediction.from(FloatArray(0), 0)
    }

    @Test
    fun scenarioDescription() {
        val s = SmartScenario(1, "X", ScenarioMetric.ACCELERATION, Comparison.GREATER, 10f, ScenarioAction.VIBRATE)
        assertEquals("Якщо Прискорення |a| > 10 м/с² → Вібрація", s.description)
        assertEquals("10", SmartScenario.formatNumber(10f))
        assertTrue(SmartScenario.formatNumber(2.5f).startsWith("2"))
        assertTrue(Comparison.LESS.test(1f, 2f))
        assertFalse(Comparison.GREATER.test(1f, 2f))
        assertEquals(2, SmartScenario.DEFAULTS.size)
    }

    @Test
    fun demoSignals() {
        for (demo in DemoSignal.entries) assertEquals(3, demo.sample(0.37).size)
        val still = DemoSignal.OFF.sample(1.0)
        assertEquals(9.81f, still[1], 1e-6f)
        val fall = DemoSignal.FALL.sample(0.1)
        assertTrue(sqrt(fall[0] * fall[0] + fall[1] * fall[1] + fall[2] * fall[2]) < 1f)
        val noFall = DemoSignal.FALL.sample(1.0)
        assertEquals(9.81f, noFall[1], 1e-6f)
    }

    @Test
    fun readingFlags() {
        assertFalse(LampReading().hasAccelData)
        assertTrue(LampReading(magnitude = 9.8f, lockedLevel = LampLevel.DIM).let { it.hasAccelData && it.isLocked })
    }
}
