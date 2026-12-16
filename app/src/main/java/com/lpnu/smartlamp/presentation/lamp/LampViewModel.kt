package com.lpnu.smartlamp.presentation.lamp

import androidx.lifecycle.viewModelScope
import com.lpnu.smartlamp.domain.system.SmartSystem
import com.lpnu.smartlamp.presentation.common.mvi.MviViewModel
import com.lpnu.smartlamp.presentation.common.mvi.UiEffect
import kotlinx.coroutines.launch

/** Л.Р. №1. Показує стан сенсорів і лампи з SmartSystem. */
class LampViewModel(private val system: SmartSystem) : MviViewModel<LampUiState, LampIntent, UiEffect>(LampUiState()) {

    init {
        viewModelScope.launch {
            system.state.collect { s ->
                val r = s.reading
                setState {
                    copy(
                        x = r.x, y = r.y, z = r.z, magnitude = r.magnitude, tiltDeg = r.tiltDeg,
                        distanceCm = r.distanceCm, maxRangeCm = r.maxRangeCm, level = r.level,
                        lockedLevel = r.lockedLevel, isListening = s.running,
                        hasAccelerometer = s.hasAccelerometer, hasProximity = s.hasProximity,
                    )
                }
            }
        }
    }

    override fun onIntent(intent: LampIntent) {
        when (intent) {
            LampIntent.ToggleLock -> system.toggleLock()
        }
    }
}
