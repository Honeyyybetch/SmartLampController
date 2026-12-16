package com.lpnu.smartlamp.presentation.control.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.control.ControlUiState
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Стан виконавчих пристроїв (ліхтарик, вібрація, сирена). */
@Composable
internal fun ActuatorsCard(state: ControlUiState) {
    SectionCard("Актуатори", accent = AlarmRed.takeIf { state.actuatorFlash }) {
        ActuatorRow(
            "Ліхтарик (прожектор)",
            if (state.torchOn) "ON" else "OFF",
            if (state.torchVirtual) "віртуальний: спалаху немає" else "CameraManager.setTorchMode",
            state.torchOn,
        )
        ActuatorRow(
            "Вібрація",
            if (state.actuatorFlash) "АКТИВНА" else "—",
            if (state.hasVibrator) "VibratorManager" else "мотора немає — лише журнал",
            state.actuatorFlash,
        )
        ActuatorRow("Сирена", if (state.actuatorFlash) "ЗВУЧИТЬ" else "—", "ToneGenerator, 2 с", state.actuatorFlash)
    }
}

@Preview(showBackground = true)
@Composable
private fun ActuatorsCardPreview() = SmartLampTheme { ActuatorsCard(PreviewStates.control) }
