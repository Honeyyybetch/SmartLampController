package com.lpnu.smartlamp.presentation.scenarios

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lpnu.smartlamp.presentation.common.components.ScreenColumn
import com.lpnu.smartlamp.presentation.common.components.ScreenHeader
import com.lpnu.smartlamp.presentation.common.mvi.UiEffect
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.scenarios.components.AlarmSettingsCard
import com.lpnu.smartlamp.presentation.scenarios.components.ScenarioFormCard
import com.lpnu.smartlamp.presentation.scenarios.components.ScenarioListCard
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun ScenariosRoute(onMessage: (String) -> Unit, viewModel: ScenariosViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { if (it is UiEffect.ShowMessage) onMessage(it.text) }
    }
    ScenariosScreen(state, viewModel::onIntent)
}

/** Л.Р. №7. Екран «Сценарії»: власні пороги тривоги і правила «Якщо X > N, тоді дія». */
@Composable
fun ScenariosScreen(state: ScenariosUiState, onIntent: (ScenariosIntent) -> Unit) {
    ScreenColumn {
        ScreenHeader("Smart-сценарії", "Налаштування порогів і правил автоматизації")
        AlarmSettingsCard(state, onIntent)
        ScenarioFormCard(state.scenarioForm, state.canAddScenario, onIntent)
        ScenarioListCard(state.scenarios, onIntent)
    }
}

@Preview(showBackground = true, heightDp = 1600)
@Composable
private fun ScenariosScreenPreview() = SmartLampTheme { ScenariosScreen(PreviewStates.scenarios) {} }
