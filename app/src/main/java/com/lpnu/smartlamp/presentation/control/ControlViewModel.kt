package com.lpnu.smartlamp.presentation.control

import androidx.lifecycle.viewModelScope
import com.lpnu.smartlamp.domain.model.ScenarioAction
import com.lpnu.smartlamp.domain.repository.SettingsRepository
import com.lpnu.smartlamp.domain.system.SmartSystem
import com.lpnu.smartlamp.presentation.common.mvi.MviViewModel
import com.lpnu.smartlamp.presentation.common.mvi.UiEffect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Л.Р. №4. DecisionEngine, актуатори, команди з Firebase /control, Manual Control. */
class ControlViewModel(
    private val system: SmartSystem,
    settings: SettingsRepository,
) : MviViewModel<ControlUiState, ControlIntent, UiEffect>(ControlUiState()) {

    init {
        viewModelScope.launch {
            combine(system.state, settings.alarmSettings) { s, t -> s to t }.collect { (s, t) ->
                setState {
                    copy(
                        autoMode = s.autoMode, alarm = s.alarm, systemState = s.systemState,
                        tiltDeg = s.reading.tiltDeg, rawTiltDeg = s.reading.rawTiltDeg, thresholds = t,
                        torchOn = s.torchOn, torchVirtual = s.torchVirtual, hasVibrator = s.hasVibrator,
                        actuatorFlash = s.actuatorFlash, manualOverride = s.manualOverride, manualTorch = s.manualTorch,
                        cloud = s.cloudCommand, link = s.cloudLink, log = s.log,
                    )
                }
            }
        }
    }

    override fun onIntent(intent: ControlIntent) {
        when (intent) {
            ControlIntent.ToggleAuto -> system.setAutoMode(!currentState.autoMode)
            ControlIntent.ToggleManualOverride -> system.setManualOverride(!currentState.manualOverride)
            is ControlIntent.SetManualTorch -> system.setManualTorch(intent.on)
            ControlIntent.TestVibration -> system.runAction(ScenarioAction.VIBRATE)
            ControlIntent.TestSiren -> system.runAction(ScenarioAction.SIREN)
            ControlIntent.Reconnect -> system.reconnectCloud()
            ControlIntent.ClearLog -> system.clearLog()
        }
    }
}
