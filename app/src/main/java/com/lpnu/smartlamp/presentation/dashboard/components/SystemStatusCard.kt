package com.lpnu.smartlamp.presentation.dashboard.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.domain.model.SystemState
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.common.components.StatusDot
import com.lpnu.smartlamp.presentation.dashboard.DashboardUiState
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.SafeGreen
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import com.lpnu.smartlamp.presentation.theme.WarningOrange

/** Великий індикатор стану всієї системи: Норма / Увага / Критичний. */
@Composable
internal fun SystemStatusCard(state: DashboardUiState) {
    val target = stateColor(state.systemState)
    val color by animateColorAsState(target, label = "state")
    SectionCard("Стан системи", accent = color.takeIf { state.systemState != SystemState.NORMAL }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusDot(color, 22.dp)
            Spacer(Modifier.width(12.dp))
            Text(state.systemState.title, style = MaterialTheme.typography.headlineSmall, color = color)
        }
        Text("Нахил: %.0f° · ${if (state.alarm) "тривога за порогом" else "пороги в нормі"}".format(state.tiltDeg))
        if (state.activeScenarios.isNotEmpty()) {
            Text("Спрацював сценарій: ${state.activeScenarios.joinToString()}", color = WarningOrange)
        }
        if (!state.running) {
            Text("Сенсори на паузі (додаток у фоні)", style = MaterialTheme.typography.bodySmall)
        }
    }
}

internal fun stateColor(state: SystemState): Color = when (state) {
    SystemState.NORMAL -> SafeGreen
    SystemState.WARNING -> WarningOrange
    SystemState.CRITICAL -> AlarmRed
}

@Preview(showBackground = true)
@Composable
private fun SystemStatusCardPreview() = SmartLampTheme { SystemStatusCard(PreviewStates.dashboard) }
