package com.lpnu.smartlamp.presentation.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.dashboard.DashboardIntent
import com.lpnu.smartlamp.presentation.dashboard.DashboardUiState
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Кнопки швидкого керування актуаторами і реле. */
@Composable
internal fun QuickActionsCard(state: DashboardUiState, onIntent: (DashboardIntent) -> Unit) {
    SectionCard("Швидке керування") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onIntent(DashboardIntent.ToggleTorch) }, modifier = Modifier.weight(1f)) {
                Text(if (state.torchOn) "Ліхтарик OFF" else "Ліхтарик ON")
            }
            FilledTonalButton(onClick = { onIntent(DashboardIntent.Vibrate) }, modifier = Modifier.weight(1f)) { Text("Вібрація") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { onIntent(DashboardIntent.Siren) }, modifier = Modifier.weight(1f)) { Text("Сирена") }
            OutlinedButton(onClick = { onIntent(DashboardIntent.Relay(on = false)) }, modifier = Modifier.weight(1f)) { Text("Реле OFF") }
            OutlinedButton(onClick = { onIntent(DashboardIntent.Relay(on = true)) }, modifier = Modifier.weight(1f)) { Text("Реле ON") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuickActionsCardPreview() = SmartLampTheme { QuickActionsCard(PreviewStates.dashboard) {} }
