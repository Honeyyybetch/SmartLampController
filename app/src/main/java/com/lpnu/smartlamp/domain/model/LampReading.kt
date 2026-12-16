package com.lpnu.smartlamp.domain.model

/**
 * Оброблений стан лампи після фільтра шуму і порогової логіки (Л.Р. №1).
 * x, y, z — відфільтровані значення; rawTiltDeg — нахил до фільтрації (для порівняння на екрані).
 */
data class LampReading(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val magnitude: Float = 0f,
    val tiltDeg: Float = 0f,
    val rawTiltDeg: Float = 0f,
    val distanceCm: Float? = null,
    val maxRangeCm: Float = 5f,
    val level: LampLevel = LampLevel.OFF,
    val lockedLevel: LampLevel? = null,
    val timestamp: Long = 0L,
) {
    val isLocked: Boolean get() = lockedLevel != null
    val hasAccelData: Boolean get() = magnitude > 0f
}
