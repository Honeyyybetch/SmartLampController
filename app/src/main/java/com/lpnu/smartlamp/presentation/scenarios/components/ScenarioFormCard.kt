package com.lpnu.smartlamp.presentation.scenarios.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.domain.logic.ScenarioValidator
import com.lpnu.smartlamp.domain.model.Comparison
import com.lpnu.smartlamp.domain.model.ScenarioAction
import com.lpnu.smartlamp.domain.model.ScenarioMetric
import com.lpnu.smartlamp.domain.model.SmartScenario
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.scenarios.ScenarioForm
import com.lpnu.smartlamp.presentation.scenarios.ScenariosIntent
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Форма «Якщо <метрика> <знак> <число>, тоді <дія>». */
@Composable
internal fun ScenarioFormCard(form: ScenarioForm, canAdd: Boolean, onIntent: (ScenariosIntent) -> Unit) {
    SectionCard("Новий сценарій") {
        OutlinedTextField(
            value = form.name,
            onValueChange = { onIntent(ScenariosIntent.NameChanged(it)) },
            label = { Text("Назва") },
            isError = form.errors.containsKey(ScenarioValidator.FIELD_NAME),
            supportingText = form.errors[ScenarioValidator.FIELD_NAME]?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OptionSelector("Якщо", ScenarioMetric.entries, form.metric, { it.title }, { onIntent(ScenariosIntent.MetricSelected(it)) })
        OptionSelector("Умова", Comparison.entries, form.comparison, { it.symbol }, { onIntent(ScenariosIntent.ComparisonSelected(it)) }, perRow = 2)
        NumberField(
            "Поріг (${SmartScenario.formatNumber(form.metric.range.start)}–${SmartScenario.formatNumber(form.metric.range.endInclusive)})",
            form.threshold, form.metric.unit, form.errors[ScenarioValidator.FIELD_THRESHOLD],
            { onIntent(ScenariosIntent.ThresholdChanged(it)) },
        )
        OptionSelector("Тоді", ScenarioAction.entries, form.action, { it.title }, { onIntent(ScenariosIntent.ActionSelected(it)) }, perRow = 2)
        NumberField("Пауза між спрацюваннями", form.cooldown, "с", form.errors[ScenarioValidator.FIELD_COOLDOWN],
            { onIntent(ScenariosIntent.CooldownChanged(it)) })
        Text(
            "Якщо ${form.metric.title} ${form.comparison.symbol} ${form.threshold.ifEmpty { "?" }} ${form.metric.unit} → ${form.action.title}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Button(
            onClick = { onIntent(ScenariosIntent.AddScenario) },
            enabled = canAdd && form.errors.isEmpty() && form.name.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (canAdd) "Додати сценарій" else "Досягнуто ліміту ${SmartScenario.MAX_SCENARIOS}") }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScenarioFormCardPreview() = SmartLampTheme { ScenarioFormCard(PreviewStates.scenarios.scenarioForm, true) {} }
