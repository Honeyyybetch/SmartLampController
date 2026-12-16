package com.lpnu.smartlamp.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoiseFilterTest {
    @Test
    fun firstValuePassesAsIs() {
        val f = NoiseFilter(60)
        assertEquals(5f, f.filter(5f, 1f, 2f)[0], 1e-6f)
    }

    @Test
    fun singleSpikeIsDamped() {
        val f = NoiseFilter(80)          // alpha = 0.2
        f.filter(0f, 9.81f, 0f)
        val spike = f.filter(30f, 9.81f, 0f)
        assertEquals(6f, spike[0], 1e-4f)   // замість 30 лише 6
    }

    @Test
    fun noSmoothingKeepsRawValue() {
        val f = NoiseFilter(0)
        f.filter(0f, 0f, 0f)
        assertEquals(30f, f.filter(30f, 0f, 0f)[0], 1e-6f)
    }

    @Test
    fun alphaIsClamped() {
        assertEquals(0.05f, NoiseFilter.alphaFor(150), 1e-6f)
        assertEquals(1f, NoiseFilter.alphaFor(-5), 1e-6f)
        val f = NoiseFilter()
        f.setSmoothing(50)
        assertEquals(0.5f, f.alpha, 1e-6f)
        f.filter(1f, 1f, 1f)
        f.reset()
        assertEquals(9f, f.filter(9f, 9f, 9f)[0], 1e-6f)
    }

    @Test
    fun confirmationGateRejectsShortSpikes() {
        val g = ConfirmationGate()
        assertFalse(g.update(true, 0, 300))
        assertFalse(g.update(true, 200, 300))
        assertFalse(g.update(false, 250, 300))      // спайк закінчився — скидання
        assertFalse(g.update(true, 300, 300))
        assertTrue(g.update(true, 600, 300))        // умова трималась 300 мс
        g.reset()
        assertTrue(g.update(true, 700, 0))          // без затримки — одразу
    }
}
