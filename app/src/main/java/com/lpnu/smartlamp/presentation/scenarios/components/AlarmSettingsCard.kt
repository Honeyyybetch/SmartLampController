package com.lpnu.smartlamp.presentation.scenarios.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.domain.logic.AlarmSettingsValidator
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.scenarios.ScenariosIntent
import com.lpnu.smartlamp.presentation.scenarios.ScenariosUiState
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Пороги тривоги і фільтр шуму, які користувач може змінити сам. */
@Composable
internal fun AlarmSettingsCard(state: ScenariosUiState, onIntent: (ScenariosIntent) -> Unit) {
    val form = state.alarmForm
    fun change(field: String): (String) -> Unit = { onIntent(ScenariosIntent.AlarmFieldChanged(field, it)) }

    SectionCard("Пороги тривоги") {
        Text(
            "Зараз: тривога при нахилі > %.0f°, знімається при < %.0f°".format(state.saved.alarmOnDeg, state.saved.alarmOffDeg),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField("Увімкнути при", form.alarmOn, "°", form.errors[AlarmSettingsValidator.FIELD_ON],
                change(AlarmSettingsValidator.FIELD_ON), Modifier.weight(1f))
            NumberField("Вимкнути при", form.alarmOff, "°", form.errors[AlarmSettingsValidator.FIELD_OFF],
                change(AlarmSettingsValidator.FIELD_OFF), Modifier.weight(1f))
        }
        NumberField("Вільне падіння: |a| менше", form.freeFall, "м/с²", form.errors[AlarmSettingsValidator.FIELD_FREE_FALL],
            change(AlarmSettingsValidator.FIELD_FREE_FALL))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField("Фільтр шуму", form.smoothing, "%", form.errors[AlarmSettingsValidator.FIELD_SMOOTHING],
                change(AlarmSettingsValidator.FIELD_SMOOTHING), Modifier.weight(1f))
            NumberField("Підтвердження", form.confirmMs, "мс", form.errors[AlarmSettingsValidator.FIELD_CONFIRM],
                change(AlarmSettingsValidator.FIELD_CONFIRM), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onIntent(ScenariosIntent.SaveAlarm) },
                enabled = form.errors.isEmpty() && state.alarmFormChanged,
                modifier = Modifier.weight(1f),
            ) { Text("Зберегти") }
            OutlinedButton(onClick = { onIntent(ScenariosIntent.ResetAlarm) }, modifier = Modifier.weight(1f)) { Text("Стандартні") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AlarmSettingsCardPreview() = SmartLampTheme { AlarmSettingsCard(PreviewStates.scenarios) {} }
