package com.lpnu.smartlamp.data.remote.mapper

import com.lpnu.smartlamp.data.remote.dto.ControlDto
import com.lpnu.smartlamp.data.remote.dto.DeviceStatusDto
import com.lpnu.smartlamp.data.remote.dto.SensorRecordDto
import com.lpnu.smartlamp.domain.model.CloudCommand
import com.lpnu.smartlamp.domain.model.DeviceReport
import com.lpnu.smartlamp.domain.model.SensorRecord

/** DTO <-> доменні моделі. Domain не знає про Gson і формат JSON. */
object CloudMapper {
    fun SensorRecord.toDto(deviceId: String) = SensorRecordDto(
        deviceId = deviceId,
        type = sensorType,
        value = sensorValue,
        actionTriggered = actionTriggered,
        activity = activity,
        systemState = systemState.name,
        timestamp = timestamp,
    )

    fun ControlDto.toDomain() = CloudCommand(ledStatus = ledStatus, ledColor = ledColor, siren = siren)

    fun CloudCommand.toDto() = ControlDto(ledStatus = ledStatus, ledColor = ledColor, siren = siren)

    fun DeviceReport.toDto() = DeviceStatusDto(
        torchOn = torchOn,
        alarm = alarm,
        systemState = systemState.name,
        activity = activity,
        lampColor = lampColor,
        lastCommand = lastCommand,
        updatedAt = updatedAt,
    )
}
