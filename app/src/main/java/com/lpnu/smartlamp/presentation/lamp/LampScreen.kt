package com.lpnu.smartlamp.presentation.lamp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lpnu.smartlamp.presentation.common.components.ScreenColumn
import com.lpnu.smartlamp.presentation.lamp.components.AccelerometerCard
import com.lpnu.smartlamp.presentation.lamp.components.LampCard
import com.lpnu.smartlamp.presentation.lamp.components.LampHeader
import com.lpnu.smartlamp.presentation.lamp.components.ProximityCard
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import org.koin.androidx.compose.koinViewModel

/** Вхід у екран: бере ViewModel з Koin і передає State у «чистий» LampScreen. */
@Composable
fun LampRoute(viewModel: LampViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LampScreen(state, viewModel::onIntent)
}

/** Л.Р. №1. Екран «Лампа»: датчик наближення, акселерометр, рівень яскравості. */
@Composable
fun LampScreen(state: LampUiState, onIntent: (LampIntent) -> Unit) {
    ScreenColumn {
        LampHeader(state)
        LampCard(state, onIntent)
        ProximityCard(state)
        AccelerometerCard(state)
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun LampScreenPreview() = SmartLampTheme { LampScreen(PreviewStates.lamp) {} }
