package com.lpnu.smartlamp.data.remote.dto

import com.google.gson.annotations.SerializedName

/** JSON-запис історії, який іде в Firebase (POST /sensorData.json). */
data class SensorRecordDto(
    @SerializedName("deviceId") val deviceId: String = "",
    @SerializedName("type") val type: String = "",
    @SerializedName("value") val value: Float = 0f,
    @SerializedName("actionTriggered") val actionTriggered: Boolean = false,
    @SerializedName("activity") val activity: String? = null,
    @SerializedName("systemState") val systemState: String = "NORMAL",
    @SerializedName("timestamp") val timestamp: Long = 0L,
)

/** Відповідь Firebase на POST: {"name": "-Nx1a2b3c"}. */
data class PushResponseDto(@SerializedName("name") val name: String? = null)

/** Вузол /control. Усі поля мають значення за замовчуванням — Gson створює об'єкт і з неповного JSON. */
data class ControlDto(
    @SerializedName("led_status") val ledStatus: Boolean = false,
    @SerializedName("led_color") val ledColor: String? = "#FFC107",
    @SerializedName("siren") val siren: Boolean = false,
)

/** Вузол /device_status — зворотний зв'язок пристрою. */
data class DeviceStatusDto(
    @SerializedName("torch_on") val torchOn: Boolean = false,
    @SerializedName("alarm") val alarm: Boolean = false,
    @SerializedName("system_state") val systemState: String = "NORMAL",
    @SerializedName("activity") val activity: String? = null,
    @SerializedName("lamp_color") val lampColor: String? = null,
    @SerializedName("last_command") val lastCommand: String = "",
    @SerializedName("updated_at") val updatedAt: Long = 0L,
)
