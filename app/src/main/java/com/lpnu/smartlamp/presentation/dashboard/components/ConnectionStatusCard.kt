package com.lpnu.smartlamp.presentation.dashboard.components

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.domain.model.CloudLinkState
import com.lpnu.smartlamp.domain.model.SyncStatus
import com.lpnu.smartlamp.domain.model.ble.ConnectionState
import com.lpnu.smartlamp.domain.model.ble.isLinkUp
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.dashboard.DashboardIntent
import com.lpnu.smartlamp.presentation.dashboard.DashboardUiState
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.LampAmber
import com.lpnu.smartlamp.presentation.theme.SafeGreen
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Статус хмарного з'єднання та Bluetooth-мока. */
@Composable
internal fun ConnectionStatusCard(state: DashboardUiState, onIntent: (DashboardIntent) -> Unit) {
    val connectAction: (@Composable () -> Unit)? =
        if (state.ble.isLinkUp) null
        else ({ TextButton(onClick = { onIntent(DashboardIntent.ConnectRelay) }) { Text("Підключити") } })
    SectionCard("Зв'язок") {
        StatusRow(
            title = "Інтернет",
            value = if (state.online) "є з'єднання" else "немає — дані накопичуються в БД",
            color = if (state.online) SafeGreen else AlarmRed,
        )
        StatusRow(
            title = "Хмара · ${state.syncStatus.title}",
            value = "Pending у БД: ${state.pendingCount} · /control: ${state.cloudLink.title}",
            color = when {
                state.syncStatus == SyncStatus.ERROR -> AlarmRed
                state.syncStatus == SyncStatus.PENDING || state.pendingCount > 20 -> LampAmber
                state.cloudLink == CloudLinkState.NOT_CONFIGURED -> Color.Gray
                else -> SafeGreen
            },
            action = { TextButton(onClick = { onIntent(DashboardIntent.SyncNow) }) { Text("Sync") } },
        )
        StatusRow(
            title = "BLE-реле · ${state.ble.title}",
            value = if (state.ble.isLinkUp) "LPNU-SmartRelay-22 на зв'язку" else "не підключено",
            color = when {
                state.ble.isLinkUp -> SafeGreen
                state.ble is ConnectionState.Disconnected -> Color.Gray
                else -> LampAmber
            },
            action = connectAction,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ConnectionStatusCardPreview() = SmartLampTheme { ConnectionStatusCard(PreviewStates.dashboard) {} }