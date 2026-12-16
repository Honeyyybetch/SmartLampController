package com.lpnu.smartlamp.presentation.control.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.control.ControlIntent
import com.lpnu.smartlamp.presentation.control.ControlUiState
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.SafeGreen
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Локальна автоматика (DecisionEngine) з порогами користувача. */
@Composable
internal fun AutoModeCard(state: ControlUiState, onIntent: (ControlIntent) -> Unit) {
    SectionCard("Автоматика (DecisionEngine)") {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "IF нахил > %.0f° THEN тривога; знімається при < %.0f°".format(
                        state.thresholds.alarmOnDeg, state.thresholds.alarmOffDeg,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    "Фільтр шуму: ${state.thresholds.smoothingPercent}%, підтвердження ${state.thresholds.confirmMs} мс",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = state.autoMode, onCheckedChange = { onIntent(ControlIntent.ToggleAuto) })
        }
        Text("Нахил: %.0f° (до фільтра %.0f°)".format(state.tiltDeg, state.rawTiltDeg))
        Text(
            if (state.alarm) "ТРИВОГА" else "Норма",
            style = MaterialTheme.typography.titleLarge,
            color = if (state.alarm) AlarmRed else SafeGreen,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AutoModeCardPreview() = SmartLampTheme { AutoModeCard(PreviewStates.control) {} }
