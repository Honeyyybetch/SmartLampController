package com.lpnu.smartlamp.presentation.cloud.components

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
import com.lpnu.smartlamp.domain.system.SmartSystem
import com.lpnu.smartlamp.presentation.cloud.CloudIntent
import com.lpnu.smartlamp.presentation.cloud.CloudUiState
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Кнопки: відправити Pending зараз, перепідключитися до /control. */
@Composable
internal fun SyncActionsCard(state: CloudUiState, onIntent: (CloudIntent) -> Unit) {
    SectionCard("Синхронізація") {
        Text(
            "Автоматично раз на ${SmartSystem.SYNC_PERIOD_MS / 1000} с і одразу після відновлення мережі. " +
                "Записи без інтернету чекають у БД (synced = 0).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onIntent(CloudIntent.SyncNow) }, modifier = Modifier.weight(1f), enabled = state.configured) {
                Text("Надіслати зараз")
            }
            OutlinedButton(onClick = { onIntent(CloudIntent.Reconnect) }, modifier = Modifier.weight(1f), enabled = state.configured) {
                Text("Перепідключити")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SyncActionsCardPreview() = SmartLampTheme { SyncActionsCard(PreviewStates.cloud) {} }
