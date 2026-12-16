package com.lpnu.smartlamp.domain.logic

import com.lpnu.smartlamp.domain.model.AlarmSettings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DecisionEngineTest {
    private fun eval(tilt: Float, was: Boolean, mag: Float = 9.8f, s: AlarmSettings = AlarmSettings()) =
        DecisionEngine.evaluate(DecisionEngine.Input(tilt, mag), was, s)

    @Test
    fun normal() {
        val d = eval(10f, false)
        assertFalse(d.alarm)
        assertTrue(d.reason.contains("Норма"))
    }

    @Test
    fun startsAboveThreshold() {
        val d = eval(46f, false)
        assertTrue(d.alarm && d.startAlarm)
    }

    @Test
    fun hysteresis() {
        assertTrue(eval(42f, true).alarm)
        assertFalse(eval(42f, true).startAlarm)
        val cleared = eval(39f, true)
        assertFalse(cleared.alarm)
        assertTrue(cleared.reason.contains("знято"))
    }

    @Test
    fun freeFall() {
        assertTrue(eval(0f, false, mag = 1.2f).alarm)
        assertFalse(eval(0f, false, mag = 0f).alarm)
    }

    @Test
    fun customThresholdsFromUser() {
        val s = AlarmSettings(alarmOnDeg = 20f, alarmOffDeg = 15f)
        assertTrue(eval(25f, false, s = s).alarm)
        assertTrue(eval(18f, true, s = s).alarm)
        assertFalse(eval(14f, true, s = s).alarm)
    }
}
