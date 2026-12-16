package com.lpnu.smartlamp.presentation.scenarios.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.domain.model.SmartScenario
import com.lpnu.smartlamp.presentation.preview.PreviewData
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Один сценарій у списку: опис, увімкнення, видалення. */
@Composable
internal fun ScenarioItem(scenario: SmartScenario, onToggle: () -> Unit, onDelete: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(scenario.name, style = MaterialTheme.typography.labelLarge)
            Text(
                "${scenario.description} · пауза ${scenario.cooldownSec} с",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = scenario.enabled, onCheckedChange = { onToggle() })
        TextButton(onClick = onDelete) { Text("✕") }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScenarioItemPreview() = SmartLampTheme { ScenarioItem(PreviewData.scenarios.first(), {}, {}) }
