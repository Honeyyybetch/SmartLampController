package com.lpnu.smartlamp.presentation.lamp

import com.lpnu.smartlamp.domain.model.LampLevel

/** Л.Р. №1. State екрана «Лампа». */
data class LampUiState(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val magnitude: Float = 0f,
    val tiltDeg: Float = 0f,
    val distanceCm: Float? = null,
    val maxRangeCm: Float = 5f,
    val level: LampLevel = LampLevel.OFF,
    val lockedLevel: LampLevel? = null,
    val isListening: Boolean = false,
    val hasAccelerometer: Boolean = true,
    val hasProximity: Boolean = true,
) {
    val isLocked: Boolean get() = lockedLevel != null
}

sealed interface LampIntent {
    data object ToggleLock : LampIntent
}
