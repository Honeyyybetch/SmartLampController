package com.lpnu.smartlamp.data.local.mapper

import com.lpnu.smartlamp.data.local.entity.SensorRecordEntity
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.domain.model.SystemState

/** Entity (Room) <-> доменна модель. Невідоме значення стану не «кладе» додаток: стає NORMAL. */
object RecordMapper {
    fun SensorRecordEntity.toDomain() = SensorRecord(
        id = id,
        timestamp = timestamp,
        sensorValue = sensorValue,
        actionTriggered = actionTriggered,
        sensorType = sensorType,
        activity = activity,
        systemState = SystemState.entries.firstOrNull { it.name == systemState } ?: SystemState.NORMAL,
        synced = synced,
    )

    fun SensorRecord.toEntity() = SensorRecordEntity(
        id = id,
        timestamp = timestamp,
        sensorValue = sensorValue,
        actionTriggered = actionTriggered,
        sensorType = sensorType,
        activity = activity,
        systemState = systemState.name,
        synced = synced,
    )
}
