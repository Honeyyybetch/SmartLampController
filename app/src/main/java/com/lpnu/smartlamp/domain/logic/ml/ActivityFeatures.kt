package com.lpnu.smartlamp.domain.logic.ml

import kotlin.math.sqrt

/**
 * Л.Р. №6. Перетворення сирих даних акселерометра у вхідний формат моделі.
 *
 * Вхід: вікно 20 вимірів (x, y, z) у м/с² — 60 чисел із CircularBuffer.
 * Вихід: тензор float32 розміром 77:
 *   [0..56]  — 19 різниць між сусідніми вимірами по осях X, Y, Z, поділені на g
 *              (наскільки швидко змінюється положення: спокій ≈ 0, біг — великі числа);
 *   [57..76] — 20 значень модуля прискорення |a| / g
 *              (≈ 1 у звичайному стані, ≈ 0 при вільному падінні, > 2 при ударі).
 *
 * Те саме перетворення виконує функція features() у ml/train_activity_model.py,
 * тому модель отримує дані в тому вигляді, на якому її навчали.
 */
object ActivityFeatures {
    const val G = 9.81f
    const val INPUT_SIZE = (CircularBuffer.WINDOW_SIZE - 1) * CircularBuffer.AXES + CircularBuffer.WINDOW_SIZE  // 77

    fun toModelInput(window: FloatArray): FloatArray {
        val n = window.size / CircularBuffer.AXES
        require(n == CircularBuffer.WINDOW_SIZE) { "Потрібно ${CircularBuffer.WINDOW_SIZE} вимірів, а є $n" }
        val input = FloatArray(INPUT_SIZE)
        var k = 0
        // 1) різниці між сусідніми вимірами (нормовані на g)
        for (i in 1 until n) {
            for (axis in 0 until CircularBuffer.AXES) {
                input[k++] = (window[i * 3 + axis] - window[(i - 1) * 3 + axis]) / G
            }
        }
        // 2) модуль прискорення кожного виміру (нормований на g)
        for (i in 0 until n) {
            val x = window[i * 3]
            val y = window[i * 3 + 1]
            val z = window[i * 3 + 2]
            input[k++] = sqrt(x * x + y * y + z * z) / G
        }
        return input
    }
}
