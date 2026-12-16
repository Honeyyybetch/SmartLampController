package com.lpnu.smartlamp.domain.logic

import com.lpnu.smartlamp.domain.model.Comparison
import com.lpnu.smartlamp.domain.model.LampReading
import com.lpnu.smartlamp.domain.model.ScenarioAction
import com.lpnu.smartlamp.domain.model.ScenarioMetric
import com.lpnu.smartlamp.domain.model.SmartScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScenarioEngineTest {
    private val shake = SmartScenario(1, "Струс", ScenarioMetric.ACCELERATION, Comparison.GREATER, 10f, ScenarioAction.VIBRATE, cooldownSec = 5)
    private fun reading(mag: Float, tilt: Float = 0f, distance: Float? = null) =
        LampReading(magnitude = mag, tiltDeg = tilt, distanceCm = distance)

    @Test
    fun firesOnRisingEdgeOnly() {
        val e = ScenarioEngine()
        assertEquals(1, e.evaluate(listOf(shake), reading(12f), 0).size)
        assertTrue(e.evaluate(listOf(shake), reading(13f), 100).isEmpty())   // умова все ще true
    }

    @Test
    fun cooldownPreventsRepeat() {
        val e = ScenarioEngine()
        e.evaluate(listOf(shake), reading(12f), 0)
        e.evaluate(listOf(shake), reading(9f), 1_000)
        assertTrue(e.evaluate(listOf(shake), reading(12f), 2_000).isEmpty())  // < 5 с
        e.evaluate(listOf(shake), reading(9f), 5_500)
        assertEquals(1, e.evaluate(listOf(shake), reading(12f), 6_000).size)
    }

    @Test
    fun disabledAndMissingValuesAreSkipped() {
        val e = ScenarioEngine()
        assertTrue(e.evaluate(listOf(shake.copy(enabled = false)), reading(20f), 0).isEmpty())
        val near = SmartScenario(2, "Близько", ScenarioMetric.DISTANCE, Comparison.LESS, 1f, ScenarioAction.TORCH_ON)
        assertTrue(e.evaluate(listOf(near), reading(9.8f, distance = null), 0).isEmpty())
        assertEquals(1, e.evaluate(listOf(near), reading(9.8f, distance = 0f), 10).size)
        e.reset()
    }

    @Test
    fun metricValues() {
        val e = ScenarioEngine()
        assertNull(e.valueOf(ScenarioMetric.TILT, LampReading()))
        assertEquals(30f, e.valueOf(ScenarioMetric.TILT, reading(9.8f, tilt = 30f))!!, 1e-6f)
        assertEquals(9.8f, e.valueOf(ScenarioMetric.ACCELERATION, reading(9.8f))!!, 1e-6f)
    }
}
