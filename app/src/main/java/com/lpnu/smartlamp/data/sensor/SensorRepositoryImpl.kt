package com.lpnu.smartlamp.data.sensor

import com.lpnu.smartlamp.domain.model.AccelReading
import com.lpnu.smartlamp.domain.model.SensorSnapshot
import com.lpnu.smartlamp.domain.repository.SensorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/** Л.Р. №1. Об'єднаний потік акселерометра і датчика наближення. */
class SensorRepositoryImpl(private val sensors: SensorDataSource) : SensorRepository {

    override val hasAccelerometer: Boolean get() = sensors.accelerometer != null
    override val hasProximity: Boolean get() = sensors.proximity != null
    override val proximityMaxRange: Float
        get() = sensors.proximity?.maximumRange?.takeIf { it > 0f } ?: DEFAULT_MAX_RANGE_CM

    override fun readings(): Flow<SensorSnapshot> {
        val accel: Flow<AccelReading?> = sensors.sensorFlow(sensors.accelerometer)
            .map<FloatArray, AccelReading?> { v -> AccelReading(v[0], v[1], v[2]) }
            .onStart { emit(null) }
        val proximity: Flow<Float?> = sensors.sensorFlow(sensors.proximity)
            .map<FloatArray, Float?> { v -> v[0] }
            .onStart { emit(null) }
        return combine(accel, proximity) { a, d -> SensorSnapshot(accel = a, distanceCm = d) }
    }

    companion object {
        const val DEFAULT_MAX_RANGE_CM = 5f
    }
}
