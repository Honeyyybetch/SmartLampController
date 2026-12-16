package com.lpnu.smartlamp.domain.repository

import com.lpnu.smartlamp.domain.model.SensorSnapshot
import kotlinx.coroutines.flow.Flow

/** Л.Р. №1. Джерело даних сенсорів. Збір Flow = registerListener, скасування = unregisterListener. */
interface SensorRepository {
    val hasAccelerometer: Boolean
    val hasProximity: Boolean
    val proximityMaxRange: Float
    fun readings(): Flow<SensorSnapshot>
}
