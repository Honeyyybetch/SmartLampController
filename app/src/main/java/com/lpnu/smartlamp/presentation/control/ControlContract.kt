package com.lpnu.smartlamp.presentation.control

import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.CloudCommand
import com.lpnu.smartlamp.domain.model.CloudLinkState
import com.lpnu.smartlamp.domain.model.LogEntry
import com.lpnu.smartlamp.domain.model.SystemState

/** Л.Р. №4. State екрана «Керування». */
data class ControlUiState(
    val autoMode: Boolean = true,
    val alarm: Boolean = false,
    val systemState: SystemState = SystemState.NORMAL,
    val tiltDeg: Float = 0f,
    val rawTiltDeg: Float = 0f,
    val thresholds: AlarmSettings = AlarmSettings(),
    val torchOn: Boolean = false,
    val torchVirtual: Boolean = true,
    val hasVibrator: Boolean = false,
    val actuatorFlash: Boolean = false,
    val manualOverride: Boolean = false,
    val manualTorch: Boolean = false,
    val cloud: CloudCommand? = null,
    val link: CloudLinkState = CloudLinkState.NOT_CONFIGURED,
    val log: List<LogEntry> = emptyList(),
)

sealed interface ControlIntent {
    data object ToggleAuto : ControlIntent
    data object ToggleManualOverride : ControlIntent
    data class SetManualTorch(val on: Boolean) : ControlIntent
    data object TestVibration : ControlIntent
    data object TestSiren : ControlIntent
    data object Reconnect : ControlIntent
    data object ClearLog : ControlIntent
}
