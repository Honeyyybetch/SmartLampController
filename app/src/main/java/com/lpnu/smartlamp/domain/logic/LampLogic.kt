package com.lpnu.smartlamp.domain.logic

import com.lpnu.smartlamp.domain.model.LampLevel
import kotlin.math.acos
import kotlin.math.sqrt

/**
 * Л.Р. №1. Порогова логіка лампи.
 *  Датчик наближення (r = d / maxRange): r < 0.2 -> BRIGHT, < 0.6 -> MEDIUM, < 1 -> DIM, інакше OFF.
 *  Акселерометр: нахил більше за поріг -> SAFETY_OFF (аварійне вимкнення).
 */
object LampLogic {
    const val NEAR_RATIO = 0.2f
    const val MID_RATIO = 0.6f
    const val TILT_LIMIT_DEG = 45f
    const val MIN_GRAVITY = 3f

    /** Чи перекинута лампа (нахил більший за поріг). */
    fun isTipped(tiltDeg: Float, limitDeg: Float = TILT_LIMIT_DEG): Boolean = tiltDeg > limitDeg

    fun magnitude(x: Float, y: Float, z: Float): Float = sqrt(x * x + y * y + z * z)

    /** Кут відхилення від вертикалі: 0° — стоїть рівно, 90° — лежить. */
    fun tiltDegrees(x: Float, y: Float, z: Float): Float {
        val g = magnitude(x, y, z)
        if (g < MIN_GRAVITY) return 0f
        val cos = (y / g).coerceIn(-1f, 1f)
        return Math.toDegrees(acos(cos).toDouble()).toFloat()
    }

    fun levelForDistance(distanceCm: Float, maxRangeCm: Float): LampLevel {
        if (maxRangeCm <= 0f) return LampLevel.OFF
        val ratio = distanceCm / maxRangeCm
        return when {
            ratio < NEAR_RATIO -> LampLevel.BRIGHT
            ratio < MID_RATIO -> LampLevel.MEDIUM
            ratio < 1f -> LampLevel.DIM
            else -> LampLevel.OFF
        }
    }

    /** Пріоритет: аварія > зафіксований рівень > датчик наближення. */
    fun resolveLevel(
        tiltDeg: Float,
        distanceCm: Float?,
        maxRangeCm: Float,
        lockedLevel: LampLevel?,
        tiltLimitDeg: Float = TILT_LIMIT_DEG,
    ): LampLevel = when {
        tiltDeg > tiltLimitDeg -> LampLevel.SAFETY_OFF
        lockedLevel != null -> lockedLevel
        distanceCm == null -> LampLevel.OFF
        else -> levelForDistance(distanceCm, maxRangeCm)
    }
}