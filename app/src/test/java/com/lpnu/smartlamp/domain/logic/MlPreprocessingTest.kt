package com.lpnu.smartlamp.domain.logic

import com.lpnu.smartlamp.domain.logic.ml.ActivityFeatures
import com.lpnu.smartlamp.domain.logic.ml.CircularBuffer
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MlPreprocessingTest {
    @Test
    fun bufferKeepsLastValuesInOrder() {
        val b = CircularBuffer(capacity = 3)
        assertEquals(0, b.snapshot().size)
        for (i in 1..5) b.add(i.toFloat(), 0f, 0f)
        assertTrue(b.isFull)
        assertEquals(listOf(3f, 4f, 5f), b.snapshot().filterIndexed { i, _ -> i % 3 == 0 })
        b.clear()
        assertFalse(b.isFull)
        assertEquals(0, b.size)
    }

    @Test
    fun partialBufferSnapshot() {
        val b = CircularBuffer(capacity = 4)
        b.add(1f, 2f, 3f)
        assertArrayEquals(floatArrayOf(1f, 2f, 3f), b.snapshot(), 0f)
    }

    @Test
    fun featuresOfStillPhone() {
        val window = FloatArray(60) { i -> if (i % 3 == 1) 9.81f else 0f }
        val input = ActivityFeatures.toModelInput(window)
        assertEquals(77, input.size)
        assertArrayEquals(FloatArray(57), input.copyOfRange(0, 57), 1e-6f)
        assertArrayEquals(FloatArray(20) { 1f }, input.copyOfRange(57, 77), 1e-4f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun wrongWindowSizeRejected() {
        ActivityFeatures.toModelInput(FloatArray(9))
    }
}
