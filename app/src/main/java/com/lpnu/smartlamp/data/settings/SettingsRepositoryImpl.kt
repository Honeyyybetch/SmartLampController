package com.lpnu.smartlamp.data.settings

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lpnu.smartlamp.core.DispatcherProvider
import com.lpnu.smartlamp.core.Logger
import com.lpnu.smartlamp.data.settings.SettingsMapper.toDomain
import com.lpnu.smartlamp.data.settings.SettingsMapper.toDomainOrNull
import com.lpnu.smartlamp.data.settings.SettingsMapper.toDto
import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.SmartScenario
import com.lpnu.smartlamp.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Л.Р. №7. Налаштування користувача у SharedPreferences (JSON через Gson).
 * Пошкоджений JSON не «кладе» додаток: помилка логується, використовуються значення за замовчуванням.
 */
class SettingsRepositoryImpl(
    private val prefs: SharedPreferences,
    private val gson: Gson,
    private val dispatchers: DispatcherProvider,
    private val logger: Logger,
) : SettingsRepository {

    private val _alarm = MutableStateFlow(loadAlarm())
    override val alarmSettings: StateFlow<AlarmSettings> = _alarm.asStateFlow()

    private val _scenarios = MutableStateFlow(loadScenarios())
    override val scenarios: StateFlow<List<SmartScenario>> = _scenarios.asStateFlow()

    override suspend fun saveAlarmSettings(settings: AlarmSettings) {
        _alarm.value = settings
        withContext(dispatchers.io) {
            prefs.edit().putString(KEY_ALARM, gson.toJson(settings.toDto())).apply()
        }
    }

    override suspend fun saveScenarios(scenarios: List<SmartScenario>) {
        _scenarios.value = scenarios
        withContext(dispatchers.io) {
            prefs.edit().putString(KEY_SCENARIOS, gson.toJson(scenarios.map { it.toDto() })).apply()
        }
    }

    private fun loadAlarm(): AlarmSettings {
        val json = prefs.getString(KEY_ALARM, null) ?: return AlarmSettings()
        return try {
            gson.fromJson(json, AlarmSettingsDto::class.java).toDomain()
        } catch (e: Exception) {
            logger.e(TAG, "Пошкоджені налаштування тривоги — використано стандартні", e)
            AlarmSettings()
        }
    }

    private fun loadScenarios(): List<SmartScenario> {
        val json = prefs.getString(KEY_SCENARIOS, null) ?: return SmartScenario.DEFAULTS
        return try {
            val type = object : TypeToken<List<ScenarioDto>>() {}.type
            gson.fromJson<List<ScenarioDto>>(json, type).orEmpty()
                .mapNotNull { it.toDomainOrNull() }
                .take(SmartScenario.MAX_SCENARIOS)
        } catch (e: Exception) {
            logger.e(TAG, "Пошкоджені сценарії — використано стандартні", e)
            SmartScenario.DEFAULTS
        }
    }

    companion object {
        const val TAG = "SmartLampSettings"
        const val PREFS_NAME = "smart_lamp_settings"
        private const val KEY_ALARM = "alarm_settings"
        private const val KEY_SCENARIOS = "scenarios"
    }
}
