package com.lpnu.smartlamp.domain.usecase

import com.lpnu.smartlamp.domain.logic.LampLogic
import com.lpnu.smartlamp.domain.logic.NoiseFilter
import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.LampReading
import com.lpnu.smartlamp.domain.model.SensorSnapshot

/**
 * Input (Л.Р. №1 + №7): сирий знімок сенсорів -> фільтр шуму -> нахил, модуль, рівень лампи.
 */
class ProcessSensorReadingUseCase(private val filter: NoiseFilter = NoiseFilter()) {

    operator fun invoke(
        snapshot: SensorSnapshot,
        previous: LampReading,
        settings: AlarmSettings,
        now: Long,
    ): LampReading {
        filter.setSmoothing(settings.smoothingPercent)
        val a = snapshot.accel
        var x = previous.x
        var y = previous.y
        var z = previous.z
        var rawTilt = previous.rawTiltDeg
        if (a != null) {
            rawTilt = LampLogic.tiltDegrees(a.x, a.y, a.z)
            val f = filter.filter(a.x, a.y, a.z)
            x = f[0]; y = f[1]; z = f[2]
        }
        val hasAccel = a != null || previous.hasAccelData
        val tilt = if (hasAccel) LampLogic.tiltDegrees(x, y, z) else 0f
        val distance = snapshot.distanceCm ?: previous.distanceCm
        return previous.copy(
            x = x, y = y, z = z,
            magnitude = if (hasAccel) LampLogic.magnitude(x, y, z) else 0f,
            tiltDeg = tilt,
            rawTiltDeg = rawTilt,
            distanceCm = distance,
            level = LampLogic.resolveLevel(tilt, distance, previous.maxRangeCm, previous.lockedLevel, settings.alarmOnDeg),
            timestamp = now,
        )
    }

    fun reset() = filter.reset()
}
