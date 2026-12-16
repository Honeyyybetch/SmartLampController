package com.lpnu.smartlamp.presentation.control.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.control.ControlIntent
import com.lpnu.smartlamp.presentation.control.ControlUiState
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Manual Control: примусове керування виконавчими пристроями. */
@Composable
internal fun ManualControlCard(state: ControlUiState, onIntent: (ControlIntent) -> Unit) {
    SectionCard("Manual Control") {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Ручний режим")
                Text(
                    "Перекриває автоматику та хмару для ліхтарика",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = state.manualOverride, onCheckedChange = { onIntent(ControlIntent.ToggleManualOverride) })
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Ліхтарик", modifier = Modifier.weight(1f))
            Switch(
                checked = state.manualTorch,
                onCheckedChange = { onIntent(ControlIntent.SetManualTorch(it)) },
                enabled = state.manualOverride,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onIntent(ControlIntent.TestVibration) }, modifier = Modifier.weight(1f)) { Text("Вібрація") }
            OutlinedButton(onClick = { onIntent(ControlIntent.TestSiren) }, modifier = Modifier.weight(1f)) { Text("Сирена") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ManualControlCardPreview() = SmartLampTheme { ManualControlCard(PreviewStates.control) {} }
