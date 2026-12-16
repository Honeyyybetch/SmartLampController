package com.lpnu.smartlamp.domain.logic

/**
 * Л.Р. №7. Фільтрація шуму акселерометра (захист від хибних спрацювань).
 *
 * 1) Низькочастотний фільтр (експоненційне згладжування, EMA):
 *      filtered = previous + alpha * (raw - previous)
 *    alpha = 1 - smoothingPercent / 100. Чим сильніше згладжування, тим менше впливає одиночний «стрибок».
 * 2) [ConfirmationGate] — умова тривоги має триматися щонайменше confirmMs мілісекунд.
 */
class NoiseFilter(smoothingPercent: Int = 60) {

    var alpha: Float = alphaFor(smoothingPercent)
        private set

    private var state: FloatArray? = null

    fun setSmoothing(percent: Int) {
        alpha = alphaFor(percent)
    }

    fun filter(x: Float, y: Float, z: Float): FloatArray {
        val prev = state
        val next = if (prev == null) {
            floatArrayOf(x, y, z)
        } else {
            floatArrayOf(
                prev[0] + alpha * (x - prev[0]),
                prev[1] + alpha * (y - prev[1]),
                prev[2] + alpha * (z - prev[2]),
            )
        }
        state = next
        return next.copyOf()
    }

    fun reset() {
        state = null
    }

    companion object {
        fun alphaFor(percent: Int): Float = 1f - percent.coerceIn(0, 95) / 100f
    }
}

/** Підтвердження умови: true, лише якщо умова безперервно тримається confirmMs. */
class ConfirmationGate {
    private var since: Long? = null

    fun update(condition: Boolean, now: Long, confirmMs: Long): Boolean {
        if (!condition) {
            since = null
            return false
        }
        val start = since ?: now.also { since = it }
        return now - start >= confirmMs
    }

    fun reset() {
        since = null
    }
}
