package com.lpnu.smartlamp.presentation.dashboard.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.preview.PreviewData
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Останні 5 записів із бази даних (☁ — у хмарі, ⏳ — чекає відправки). */
@Composable
internal fun LatestRecordsCard(records: List<SensorRecord>) {
    SectionCard("Останні записи БД") {
        if (records.isEmpty()) Text("Записів ще немає", style = MaterialTheme.typography.bodySmall)
        records.forEach { RecordRow(it) }
    }
}

@Preview(showBackground = true)
@Composable
private fun LatestRecordsCardPreview() = SmartLampTheme { LatestRecordsCard(PreviewData.records.take(5)) }
