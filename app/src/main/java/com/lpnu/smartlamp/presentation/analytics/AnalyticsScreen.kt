package com.lpnu.smartlamp.presentation.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lpnu.smartlamp.presentation.analytics.components.AlarmHistoryCard
import com.lpnu.smartlamp.presentation.analytics.components.AnalyticsStatsCard
import com.lpnu.smartlamp.presentation.analytics.components.HistoryControlsCard
import com.lpnu.smartlamp.presentation.analytics.components.SensorLineChart
import com.lpnu.smartlamp.presentation.common.components.ScreenColumn
import com.lpnu.smartlamp.presentation.common.components.ScreenHeader
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun AnalyticsRoute(viewModel: AnalyticsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AnalyticsScreen(state, viewModel::onIntent)
}

/** Л.Р. №5. Екран «Аналітика»: графік з БД Room, статистика, історія спрацювань. */
@Composable
fun AnalyticsScreen(state: AnalyticsUiState, onIntent: (AnalyticsIntent) -> Unit) {
    ScreenColumn {
        ScreenHeader("Аналітика · Room", "View → ViewModel → Repository → Room (SQLite)")
        AnalyticsStatsCard(state)
        SensorLineChart(state.records, state.thresholdDeg)
        HistoryControlsCard(state, onIntent)
        AlarmHistoryCard(state.lastAlarms)
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun AnalyticsScreenPreview() = SmartLampTheme { AnalyticsScreen(PreviewStates.analytics) {} }
