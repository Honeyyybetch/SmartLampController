package com.lpnu.smartlamp.presentation.cloud.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.domain.model.SyncStatus
import com.lpnu.smartlamp.presentation.cloud.CloudUiState
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.common.components.StatusDot
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.LampAmber
import com.lpnu.smartlamp.presentation.theme.SafeGreen
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Індикатор «Хмарна синхронізація»: зелений — успіх, червоний — помилка, жовтий — Pending. */
@Composable
internal fun SyncIndicatorCard(state: CloudUiState) {
    val color = syncColor(state.status)
    val time = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    SectionCard("Хмарна синхронізація", accent = color.takeIf { state.status == SyncStatus.ERROR }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusDot(color, 18.dp)
            Spacer(Modifier.width(10.dp))
            Text(state.status.title, style = MaterialTheme.typography.titleLarge, color = color)
        }
        Text(
            "Мережа: ${if (state.online) "є інтернет" else "немає інтернету"} · Firebase: ${state.link.title}",
            color = if (state.online) MaterialTheme.colorScheme.onSurface else AlarmRed,
        )
        Text(
            "Остання успішна відправка: ${state.lastSuccessAt?.let { time.format(Date(it)) } ?: "—"}",
            style = MaterialTheme.typography.bodySmall,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            CounterItem("Надіслано", state.sentCount, SafeGreen)
            CounterItem("Pending у БД", state.pendingCount, LampAmber)
            CounterItem("Помилок", state.failedCount, AlarmRed)
        }
        if (state.baseUrl.isNotEmpty()) {
            Text(state.baseUrl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

internal fun syncColor(status: SyncStatus): Color = when (status) {
    SyncStatus.OK -> SafeGreen
    SyncStatus.ERROR -> AlarmRed
    SyncStatus.PENDING -> LampAmber
    SyncStatus.NOT_CONFIGURED, SyncStatus.IDLE -> Color.Gray
}

@Preview(showBackground = true)
@Composable
private fun SyncIndicatorCardPreview() = SmartLampTheme { SyncIndicatorCard(PreviewStates.cloud) }
