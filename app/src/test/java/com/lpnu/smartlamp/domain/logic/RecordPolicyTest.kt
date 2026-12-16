package com.lpnu.smartlamp.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordPolicyTest {
    private val last = RecordPolicy.Last(10_000, 10f, false)

    @Test
    fun rules() {
        assertTrue(RecordPolicy.shouldRecord(null, 0, 10f, false, false))
        assertFalse(RecordPolicy.shouldRecord(last, 10_500, 11f, false, false))
        assertTrue(RecordPolicy.shouldRecord(last, 11_000, 11f, false, false))
        assertTrue(RecordPolicy.shouldRecord(last, 10_200, 15f, false, false))
        assertTrue(RecordPolicy.shouldRecord(last, 10_200, 10f, true, false))
        assertFalse(RecordPolicy.shouldRecord(last, 10_050, 50f, true, false))
        assertEquals(250L, RecordPolicy.interval(true))
        assertTrue(RecordPolicy.shouldRecord(last, 10_300, 10f, false, true))
    }
}
