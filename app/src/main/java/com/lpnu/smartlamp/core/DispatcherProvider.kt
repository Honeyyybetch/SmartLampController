package com.lpnu.smartlamp.core

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Диспетчери корутин передаються через DI, щоб у тестах їх можна було підмінити.
 *  io      — база даних і мережа;
 *  default — CPU-інтенсивна робота (inference ML-моделі);
 */
interface DispatcherProvider {
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
}

object DefaultDispatcherProvider : DispatcherProvider {
    override val io: CoroutineDispatcher = Dispatchers.IO
    override val default: CoroutineDispatcher = Dispatchers.Default
}

/** Джерело часу (у тестах — керований годинник). */
fun interface Clock {
    fun now(): Long
}

object SystemClock : Clock {
    override fun now(): Long = System.currentTimeMillis()
}
