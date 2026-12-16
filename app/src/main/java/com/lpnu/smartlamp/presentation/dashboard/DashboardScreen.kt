package com.lpnu.smartlamp.presentation.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lpnu.smartlamp.presentation.common.components.ScreenColumn
import com.lpnu.smartlamp.presentation.common.components.ScreenHeader
import com.lpnu.smartlamp.presentation.dashboard.components.AiInsightsCard
import com.lpnu.smartlamp.presentation.dashboard.components.ConnectionStatusCard
import com.lpnu.smartlamp.presentation.dashboard.components.LatestRecordsCard
import com.lpnu.smartlamp.presentation.dashboard.components.QuickActionsCard
import com.lpnu.smartlamp.presentation.dashboard.components.SystemStatusCard
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun DashboardRoute(viewModel: DashboardViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DashboardScreen(state, viewModel::onIntent)
}

/** Л.Р. №7. Головний екран смарт-системи. */
@Composable
fun DashboardScreen(state: DashboardUiState, onIntent: (DashboardIntent) -> Unit) {
    ScreenColumn {
        ScreenHeader("Smart Lamp Controller", "Варіант 22 · Dashboard усієї системи")
        SystemStatusCard(state)
        AiInsightsCard(state, onIntent)
        QuickActionsCard(state, onIntent)
        ConnectionStatusCard(state, onIntent)
        LatestRecordsCard(state.latestRecords)
    }
}

@Preview(showBackground = true, heightDp = 1600)
@Composable
private fun DashboardScreenPreview() = SmartLampTheme { DashboardScreen(PreviewStates.dashboard) {} }
