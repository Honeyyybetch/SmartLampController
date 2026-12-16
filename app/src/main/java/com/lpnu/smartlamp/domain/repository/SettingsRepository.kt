package com.lpnu.smartlamp.domain.repository

import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.SmartScenario
import kotlinx.coroutines.flow.StateFlow

/** Л.Р. №7. Налаштування користувача (пороги, сценарії). */
interface SettingsRepository {
    val alarmSettings: StateFlow<AlarmSettings>
    val scenarios: StateFlow<List<SmartScenario>>
    suspend fun saveAlarmSettings(settings: AlarmSettings)
    suspend fun saveScenarios(scenarios: List<SmartScenario>)
}
