package com.lpnu.smartlamp.presentation.analytics.components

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
import com.lpnu.smartlamp.presentation.analytics.AnalyticsIntent
import com.lpnu.smartlamp.presentation.analytics.AnalyticsUiState
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

@Composable
internal fun HistoryControlsCard(state: AnalyticsUiState, onIntent: (AnalyticsIntent) -> Unit) {
    SectionCard("Запис у базу даних") {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Записувати вимірювання")
                Text(
                    "Таблиця sensor_records у smart_lamp.db (Database Inspector)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = state.recording, onCheckedChange = { onIntent(AnalyticsIntent.ToggleRecording) })
        }
        OutlinedButton(onClick = { onIntent(AnalyticsIntent.ClearHistory) }) { Text("Очистити історію") }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryControlsCardPreview() = SmartLampTheme { HistoryControlsCard(PreviewStates.analytics) {} }
