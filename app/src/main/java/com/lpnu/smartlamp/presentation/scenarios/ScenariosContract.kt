package com.lpnu.smartlamp.presentation.scenarios

import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.Comparison
import com.lpnu.smartlamp.domain.model.ScenarioAction
import com.lpnu.smartlamp.domain.model.ScenarioMetric
import com.lpnu.smartlamp.domain.model.SmartScenario

/** Поля форми порогів тривоги (як ввів користувач) + помилки по полях. */
data class AlarmForm(
    val alarmOn: String = "45",
    val alarmOff: String = "40",
    val freeFall: String = "3",
    val smoothing: String = "60",
    val confirmMs: String = "300",
    val errors: Map<String, String> = emptyMap(),
) {
    companion object {
        fun from(s: AlarmSettings) = AlarmForm(
            alarmOn = SmartScenario.formatNumber(s.alarmOnDeg),
            alarmOff = SmartScenario.formatNumber(s.alarmOffDeg),
            freeFall = SmartScenario.formatNumber(s.freeFallG),
            smoothing = s.smoothingPercent.toString(),
            confirmMs = s.confirmMs.toString(),
        )
    }
}

/** Форма нового Smart-сценарію. */
data class ScenarioForm(
    val name: String = "",
    val metric: ScenarioMetric = ScenarioMetric.ACCELERATION,
    val comparison: Comparison = Comparison.GREATER,
    val threshold: String = "10",
    val action: ScenarioAction = ScenarioAction.VIBRATE,
    val cooldown: String = "10",
    val errors: Map<String, String> = emptyMap(),
)

/** Л.Р. №7. State екрана «Сценарії». */
data class ScenariosUiState(
    val saved: AlarmSettings = AlarmSettings(),
    val alarmForm: AlarmForm = AlarmForm(),
    val scenarioForm: ScenarioForm = ScenarioForm(),
    val scenarios: List<SmartScenario> = emptyList(),
) {
    val canAddScenario: Boolean get() = scenarios.size < SmartScenario.MAX_SCENARIOS
    val alarmFormChanged: Boolean get() = alarmForm.copy(errors = emptyMap()) != AlarmForm.from(saved)
}

sealed interface ScenariosIntent {
    data class AlarmFieldChanged(val field: String, val value: String) : ScenariosIntent
    data object SaveAlarm : ScenariosIntent
    data object ResetAlarm : ScenariosIntent
    data class NameChanged(val value: String) : ScenariosIntent
    data class MetricSelected(val metric: ScenarioMetric) : ScenariosIntent
    data class ComparisonSelected(val comparison: Comparison) : ScenariosIntent
    data class ThresholdChanged(val value: String) : ScenariosIntent
    data class ActionSelected(val action: ScenarioAction) : ScenariosIntent
    data class CooldownChanged(val value: String) : ScenariosIntent
    data object AddScenario : ScenariosIntent
    data class ToggleScenario(val id: Long) : ScenariosIntent
    data class DeleteScenario(val id: Long) : ScenariosIntent
}
