package com.lpnu.smartlamp.presentation.analytics.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.preview.PreviewData
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Історія спрацювань системи безпеки — доступна навіть без інтернету. */
@Composable
internal fun AlarmHistoryCard(alarms: List<SensorRecord>) {
    val time = remember { SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault()) }
    SectionCard("Останні спрацювання тривоги") {
        if (alarms.isEmpty()) Text("Тривог ще не було", style = MaterialTheme.typography.bodySmall)
        alarms.forEach { r ->
            Text(
                "${time.format(Date(r.timestamp))} — нахил %.0f°".format(r.sensorValue) + (r.activity?.let { " · ML: $it" } ?: ""),
                color = AlarmRed,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AlarmHistoryCardPreview() = SmartLampTheme { AlarmHistoryCard(PreviewData.records.filter { it.actionTriggered }) }
