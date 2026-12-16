package com.lpnu.smartlamp.domain.usecase

import com.lpnu.smartlamp.domain.logic.AlarmSettingsInput
import com.lpnu.smartlamp.domain.logic.AlarmSettingsValidator
import com.lpnu.smartlamp.domain.logic.ScenarioInput
import com.lpnu.smartlamp.domain.logic.ScenarioValidator
import com.lpnu.smartlamp.domain.logic.ValidationResult
import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.SmartScenario
import com.lpnu.smartlamp.domain.repository.SettingsRepository

/** Л.Р. №7. Перевірити й зберегти пороги тривоги. Некоректні дані не зберігаються. */
class SaveAlarmSettingsUseCase(private val settings: SettingsRepository) {
    suspend operator fun invoke(input: AlarmSettingsInput): ValidationResult<AlarmSettings> {
        val result = AlarmSettingsValidator.validate(input)
        result.value?.let { settings.saveAlarmSettings(it) }
        return result
    }

    suspend fun reset() = settings.saveAlarmSettings(AlarmSettings())
}

/** Л.Р. №7. Додати, увімкнути/вимкнути, видалити Smart-сценарій. */
class ManageScenariosUseCase(private val settings: SettingsRepository) {

    suspend fun add(input: ScenarioInput): ValidationResult<SmartScenario> {
        val current = settings.scenarios.value
        val newId = (current.maxOfOrNull { it.id } ?: 0L) + 1
        val result = ScenarioValidator.validate(input, current, newId)
        result.value?.let { settings.saveScenarios(current + it) }
        return result
    }

    suspend fun toggle(id: Long) {
        settings.saveScenarios(settings.scenarios.value.map { if (it.id == id) it.copy(enabled = !it.enabled) else it })
    }

    suspend fun delete(id: Long) {
        settings.saveScenarios(settings.scenarios.value.filterNot { it.id == id })
    }
}
