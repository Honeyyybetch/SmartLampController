package com.lpnu.smartlamp.presentation.cloud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lpnu.smartlamp.presentation.cloud.components.NotConfiguredCard
import com.lpnu.smartlamp.presentation.cloud.components.PayloadCard
import com.lpnu.smartlamp.presentation.cloud.components.SyncActionsCard
import com.lpnu.smartlamp.presentation.cloud.components.SyncIndicatorCard
import com.lpnu.smartlamp.presentation.common.components.LogConsoleCard
import com.lpnu.smartlamp.presentation.common.components.ScreenColumn
import com.lpnu.smartlamp.presentation.common.components.ScreenHeader
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun CloudRoute(viewModel: CloudViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CloudScreen(state, viewModel::onIntent)
}

/** Л.Р. №3. Екран «Хмара»: індикатор синхронізації, Pending у БД, останній JSON, журнал. */
@Composable
fun CloudScreen(state: CloudUiState, onIntent: (CloudIntent) -> Unit) {
    ScreenColumn {
        ScreenHeader("Хмара · Firebase", "Room (Pending) → Repository → Retrofit → Firebase REST")
        SyncIndicatorCard(state)
        if (!state.configured) NotConfiguredCard()
        SyncActionsCard(state, onIntent)
        PayloadCard(state.lastPayloadJson)
        LogConsoleCard("Журнал синхронізації", state.log, onClear = { onIntent(CloudIntent.ClearLog) })
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun CloudScreenPreview() = SmartLampTheme { CloudScreen(PreviewStates.cloud) {} }
