package com.lpnu.smartlamp.domain.model

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Л.Р. №6. Генератор тестового сигналу акселерометра для перевірки моделі в емуляторі.
 */
enum class DemoSignal(val title: String) {
    OFF("Реальний сенсор"),
    WALKING("Імітація ходьби"),
    RUNNING("Імітація бігу"),
    FALL("Імітація падіння");

    /** Вимір (x, y, z) у момент часу [tSec]. Телефон стоїть вертикально: g по осі Y. */
    fun sample(tSec: Double): FloatArray = when (this) {
        OFF -> floatArrayOf(0f, G, 0f)
        WALKING -> swing(tSec, amplitudeDeg = 25.0, freqHz = 1.6, bob = 1.0)
        RUNNING -> swing(tSec, amplitudeDeg = 90.0, freqHz = 3.0, bob = 4.0)
        FALL -> if (tSec % 2.0 < 0.4) floatArrayOf(0.1f, 0.3f, 0.1f) else floatArrayOf(0f, G, 0f)
    }

    private fun swing(t: Double, amplitudeDeg: Double, freqHz: Double, bob: Double): FloatArray {
        val angle = amplitudeDeg * PI / 180 * sin(2 * PI * freqHz * t)
        val scale = 1 + bob * sin(4 * PI * freqHz * t) / G
        return floatArrayOf((G * sin(angle) * scale).toFloat(), (G * cos(angle) * scale).toFloat(), 0f)
    }

    private companion object {
        const val G = 9.81f
    }
}
