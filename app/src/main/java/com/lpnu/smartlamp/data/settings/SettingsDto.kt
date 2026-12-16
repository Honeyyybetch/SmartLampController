package com.lpnu.smartlamp.data.settings

import com.google.gson.annotations.SerializedName

/** Як налаштування зберігаються у SharedPreferences (JSON). */
data class AlarmSettingsDto(
    @SerializedName("alarmOnDeg") val alarmOnDeg: Float? = null,
    @SerializedName("alarmOffDeg") val alarmOffDeg: Float? = null,
    @SerializedName("freeFallG") val freeFallG: Float? = null,
    @SerializedName("smoothingPercent") val smoothingPercent: Int? = null,
    @SerializedName("confirmMs") val confirmMs: Long? = null,
)

data class ScenarioDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("metric") val metric: String? = null,
    @SerializedName("comparison") val comparison: String? = null,
    @SerializedName("threshold") val threshold: Float? = null,
    @SerializedName("action") val action: String? = null,
    @SerializedName("cooldownSec") val cooldownSec: Int? = null,
    @SerializedName("enabled") val enabled: Boolean? = null,
)
