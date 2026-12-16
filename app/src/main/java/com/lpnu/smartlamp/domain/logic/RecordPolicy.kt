package com.lpnu.smartlamp.domain.logic

import kotlin.math.abs

/**
 * Л.Р. №5. Коли записувати вимірювання в БД.
 *  1. Суттєва зміна (нахил ≥ MIN_DELTA_DEG або змінився стан) — одразу, але не частіше MIN_GAP_MS.
 *  2. Таймер: раз на 1 с; у режимі «Біг» (Л.Р. №6) — раз на 0,25 с.
 */
object RecordPolicy {
    const val MIN_DELTA_DEG = 2f
    const val MIN_GAP_MS = 100L
    const val NORMAL_INTERVAL_MS = 1_000L
    const val FAST_INTERVAL_MS = 250L

    data class Last(val timestamp: Long, val value: Float, val action: Boolean)

    fun interval(fast: Boolean): Long = if (fast) FAST_INTERVAL_MS else NORMAL_INTERVAL_MS

    fun shouldRecord(last: Last?, now: Long, value: Float, action: Boolean, fast: Boolean): Boolean {
        if (last == null) return true
        val elapsed = now - last.timestamp
        if (elapsed >= interval(fast)) return true
        if (elapsed < MIN_GAP_MS) return false
        return action != last.action || abs(value - last.value) >= MIN_DELTA_DEG
    }
}
