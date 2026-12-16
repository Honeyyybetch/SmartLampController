package com.lpnu.smartlamp.presentation.analytics.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.domain.logic.RecordPolicy
import com.lpnu.smartlamp.presentation.analytics.AnalyticsUiState
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.LampAmber
import com.lpnu.smartlamp.presentation.theme.SafeGreen
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

@Composable
internal fun AnalyticsStatsCard(state: AnalyticsUiState) {
    SectionCard("Статистика") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            StatItem("Записів у БД", "${state.totalCount}", MaterialTheme.colorScheme.primary)
            StatItem("Не в хмарі", "${state.unsyncedCount}", LampAmber)
            StatItem("Тривог/год", "${state.alarmsLastHour}", AlarmRed)
            StatItem("Нахил", "%.0f°".format(state.currentValue), if (state.currentAlarm) AlarmRed else SafeGreen)
        }
        Text(
            "Запис у БД: раз на ${RecordPolicy.interval(state.fastMode)} мс" +
                (if (state.fastMode) " (ML бачить «Біг»)" else "") +
                " або при зміні ≥ ${RecordPolicy.MIN_DELTA_DEG.toInt()}°",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AnalyticsStatsCardPreview() = SmartLampTheme { AnalyticsStatsCard(PreviewStates.analytics) }
