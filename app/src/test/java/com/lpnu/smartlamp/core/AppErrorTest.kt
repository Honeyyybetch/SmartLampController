package com.lpnu.smartlamp.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppErrorTest {
    @Test
    fun technicalErrorsShowGenericMessage() {
        val e = IllegalStateException("json broken").toAppError()
        assertTrue(e.isTechnical)
        assertEquals("Something went wrong", e.userMessage)
    }

    @Test
    fun businessErrorsKeepTheirText() {
        val e = AppException(AppError.NoInternet).toAppError()
        assertEquals(AppError.NoInternet, e)
        assertFalse(e.isTechnical)
        assertFalse(AppError.StorageFull.isTechnical)
    }

    @Test
    fun noOpLoggerAndClock() {
        NoOpLogger.d("t", "m")
        NoOpLogger.e("t", "m", RuntimeException())
        assertTrue(SystemClock.now() > 0)
        assertTrue(DefaultDispatcherProvider.io !== DefaultDispatcherProvider.default)
    }
}
