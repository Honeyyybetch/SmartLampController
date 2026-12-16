package com.lpnu.smartlamp.presentation.scenarios

import androidx.lifecycle.viewModelScope
import com.lpnu.smartlamp.core.Logger
import com.lpnu.smartlamp.core.toAppError
import com.lpnu.smartlamp.domain.logic.AlarmSettingsInput
import com.lpnu.smartlamp.domain.logic.AlarmSettingsValidator
import com.lpnu.smartlamp.domain.logic.InputValidator
import com.lpnu.smartlamp.domain.logic.ScenarioInput
import com.lpnu.smartlamp.domain.logic.ScenarioValidator
import com.lpnu.smartlamp.domain.repository.SettingsRepository
import com.lpnu.smartlamp.domain.usecase.ManageScenariosUseCase
import com.lpnu.smartlamp.domain.usecase.SaveAlarmSettingsUseCase
import com.lpnu.smartlamp.presentation.common.mvi.MviViewModel
import com.lpnu.smartlamp.presentation.common.mvi.UiEffect
import kotlinx.coroutines.launch

/**
 * Л.Р. №7. Налаштування порогів тривоги та Smart-сценаріїв.
 * Ввід перевіряється одразу (помилки під полями), а зберігається лише коректний.
 */
class ScenariosViewModel(
    settings: SettingsRepository,
    private val saveAlarm: SaveAlarmSettingsUseCase,
    private val manageScenarios: ManageScenariosUseCase,
    private val logger: Logger,
) : MviViewModel<ScenariosUiState, ScenariosIntent, UiEffect>(ScenariosUiState()) {

    init {
        viewModelScope.launch {
            settings.alarmSettings.collect { saved ->
                val keepEditing = currentState.alarmFormChanged
                setState { copy(saved = saved, alarmForm = if (keepEditing) alarmForm else AlarmForm.from(saved)) }
            }
        }
        viewModelScope.launch { settings.scenarios.collect { setState { copy(scenarios = it) } } }
    }

    override fun onIntent(intent: ScenariosIntent) {
        when (intent) {
            is ScenariosIntent.AlarmFieldChanged -> updateAlarmField(intent.field, sanitize(intent.value))
            ScenariosIntent.SaveAlarm -> safeLaunch {
                val result = saveAlarm(currentState.alarmForm.toInput())
                setState { copy(alarmForm = alarmForm.copy(errors = result.errors)) }
                sendEffect(UiEffect.ShowMessage(if (result.isValid) "Пороги збережено" else "Виправте помилки у формі"))
            }
            ScenariosIntent.ResetAlarm -> safeLaunch {
                saveAlarm.reset()
                setState { copy(alarmForm = AlarmForm.from(saved)) }
                sendEffect(UiEffect.ShowMessage("Повернуто стандартні пороги"))
            }
            is ScenariosIntent.NameChanged -> updateScenario { copy(name = intent.value.take(ScenarioNameLimit)) }
            is ScenariosIntent.MetricSelected -> updateScenario { copy(metric = intent.metric) }
            is ScenariosIntent.ComparisonSelected -> updateScenario { copy(comparison = intent.comparison) }
            is ScenariosIntent.ThresholdChanged -> updateScenario { copy(threshold = sanitize(intent.value)) }
            is ScenariosIntent.ActionSelected -> updateScenario { copy(action = intent.action) }
            is ScenariosIntent.CooldownChanged -> updateScenario { copy(cooldown = sanitize(intent.value)) }
            ScenariosIntent.AddScenario -> safeLaunch {
                val result = manageScenarios.add(currentState.scenarioForm.toInput())
                if (result.isValid) {
                    setState { copy(scenarioForm = ScenarioForm()) }
                    sendEffect(UiEffect.ShowMessage("Сценарій «${result.value?.name}» додано"))
                } else {
                    setState { copy(scenarioForm = scenarioForm.copy(errors = result.errors)) }
                    sendEffect(UiEffect.ShowMessage(result.errors[ScenarioValidator.FIELD_LIMIT] ?: "Виправте помилки у формі"))
                }
            }
            is ScenariosIntent.ToggleScenario -> safeLaunch { manageScenarios.toggle(intent.id) }
            is ScenariosIntent.DeleteScenario -> safeLaunch { manageScenarios.delete(intent.id) }
        }
    }

    /** Ввід: лише цифри, кома/крапка і мінус, не довше за ліміт — «сміття» навіть не потрапить у поле. */
    private fun sanitize(raw: String): String =
        raw.filter { it.isDigit() || it == '.' || it == ',' || it == '-' }.take(InputValidator.MAX_INPUT_LENGTH)

    private fun updateAlarmField(field: String, value: String) {
        val form = when (field) {
            AlarmSettingsValidator.FIELD_ON -> currentState.alarmForm.copy(alarmOn = value)
            AlarmSettingsValidator.FIELD_OFF -> currentState.alarmForm.copy(alarmOff = value)
            AlarmSettingsValidator.FIELD_FREE_FALL -> currentState.alarmForm.copy(freeFall = value)
            AlarmSettingsValidator.FIELD_SMOOTHING -> currentState.alarmForm.copy(smoothing = value)
            AlarmSettingsValidator.FIELD_CONFIRM -> currentState.alarmForm.copy(confirmMs = value)
            else -> return
        }
        setState { copy(alarmForm = form.copy(errors = AlarmSettingsValidator.validate(form.toInput()).errors)) }
    }

    private fun updateScenario(change: ScenarioForm.() -> ScenarioForm) {
        val form = currentState.scenarioForm.change()
        val errors = ScenarioValidator.validate(form.toInput(), currentState.scenarios, 0).errors
            .filterKeys { it != ScenarioValidator.FIELD_NAME || form.name.isNotEmpty() }
        setState { copy(scenarioForm = form.copy(errors = errors)) }
    }

    private fun safeLaunch(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                logger.e(TAG, "Помилка збереження налаштувань", e)
                sendEffect(UiEffect.error(e.toAppError()))
            }
        }
    }

    private fun AlarmForm.toInput() = AlarmSettingsInput(alarmOn, alarmOff, freeFall, smoothing, confirmMs)
    private fun ScenarioForm.toInput() = ScenarioInput(name, metric, comparison, threshold, action, cooldown)

    companion object {
        const val TAG = "SmartLampSettings"
        private const val ScenarioNameLimit = 40
    }
}
