package com.lpnu.smartlamp.domain.logic

import com.lpnu.smartlamp.domain.model.LampLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class LampLogicTest {
    @Test
    fun uprightPhoneHasZeroTilt() {
        assertEquals(0f, LampLogic.tiltDegrees(0f, 9.81f, 0f), 0.5f)
    }

    @Test
    fun lyingPhoneHas90DegreesTilt() {
        assertEquals(90f, LampLogic.tiltDegrees(0f, 0f, 9.81f), 0.5f)
    }

    @Test
    fun freeFallGivesZeroTilt() {
        assertEquals(0f, LampLogic.tiltDegrees(0.1f, 0.1f, 0.1f), 0.001f)
    }

    @Test
    fun distanceThresholds() {
        assertEquals(LampLevel.BRIGHT, LampLogic.levelForDistance(0.5f, 5f))
        assertEquals(LampLevel.MEDIUM, LampLogic.levelForDistance(2f, 5f))
        assertEquals(LampLevel.DIM, LampLogic.levelForDistance(4f, 5f))
        assertEquals(LampLevel.OFF, LampLogic.levelForDistance(5f, 5f))
        assertEquals(LampLevel.OFF, LampLogic.levelForDistance(1f, 0f))
    }

    @Test
    fun resolvePriority() {
        assertEquals(LampLevel.SAFETY_OFF, LampLogic.resolveLevel(60f, 0f, 5f, LampLevel.DIM))
        assertEquals(LampLevel.DIM, LampLogic.resolveLevel(0f, 0f, 5f, LampLevel.DIM))
        assertEquals(LampLevel.OFF, LampLogic.resolveLevel(0f, null, 5f, null))
        assertEquals(LampLevel.BRIGHT, LampLogic.resolveLevel(0f, 0f, 5f, null))
        assertEquals(LampLevel.SAFETY_OFF, LampLogic.resolveLevel(31f, 0f, 5f, null, tiltLimitDeg = 30f))
    }
}
