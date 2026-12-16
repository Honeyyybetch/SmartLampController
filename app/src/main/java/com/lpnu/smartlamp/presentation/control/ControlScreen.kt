package com.lpnu.smartlamp.presentation.control

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lpnu.smartlamp.presentation.common.components.LogConsoleCard
import com.lpnu.smartlamp.presentation.common.components.ScreenColumn
import com.lpnu.smartlamp.presentation.common.components.ScreenHeader
import com.lpnu.smartlamp.presentation.control.components.ActuatorsCard
import com.lpnu.smartlamp.presentation.control.components.AutoModeCard
import com.lpnu.smartlamp.presentation.control.components.CloudLampCard
import com.lpnu.smartlamp.presentation.control.components.ManualControlCard
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun ControlRoute(viewModel: ControlViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ControlScreen(state, viewModel::onIntent)
}

/** Л.Р. №4. Екран «Керування»: віртуальна лампа з хмари, актуатори, автоматика, Manual Control. */
@Composable
fun ControlScreen(state: ControlUiState, onIntent: (ControlIntent) -> Unit) {
    ScreenColumn {
        ScreenHeader("Керування актуаторами", "DecisionEngine · SmartActuator · Firebase /control")
        CloudLampCard(state, onIntent)
        ActuatorsCard(state)
        AutoModeCard(state, onIntent)
        ManualControlCard(state, onIntent)
        LogConsoleCard("Журнал рішень", state.log, onClear = { onIntent(ControlIntent.ClearLog) })
    }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun ControlScreenPreview() = SmartLampTheme { ControlScreen(PreviewStates.control) {} }
