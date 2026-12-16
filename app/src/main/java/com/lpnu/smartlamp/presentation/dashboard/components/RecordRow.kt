package com.lpnu.smartlamp.presentation.dashboard.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.presentation.preview.PreviewData
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Один запис з БД: час, нахил, стан, ML, чи відправлено в хмару. */
@Composable
internal fun RecordRow(record: SensorRecord) {
    val time = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    Row(Modifier.fillMaxWidth()) {
        Text(time.format(Date(record.timestamp)), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
        Text(
            "  %5.1f°  ".format(record.sensorValue),
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            "${record.systemState.title} · ${record.activity ?: "—"}",
            color = stateColor(record.systemState),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
        Text(if (record.synced) "☁" else "⏳", style = MaterialTheme.typography.bodySmall)
    }
}

@Preview(showBackground = true)
@Composable
private fun RecordRowPreview() = SmartLampTheme { RecordRow(PreviewData.records[4]) }
