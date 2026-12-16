package com.lpnu.smartlamp.presentation.dashboard

import com.lpnu.smartlamp.domain.model.ActivityPrediction
import com.lpnu.smartlamp.domain.model.CloudLinkState
import com.lpnu.smartlamp.domain.model.DemoSignal
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.domain.model.SyncStatus
import com.lpnu.smartlamp.domain.model.SystemState
import com.lpnu.smartlamp.domain.model.ble.ConnectionState

/** Л.Р. №7. State головного екрана (Dashboard). */
data class DashboardUiState(
    val running: Boolean = false,
    val systemState: SystemState = SystemState.NORMAL,
    val alarm: Boolean = false,
    val tiltDeg: Float = 0f,
    val activeScenarios: List<String> = emptyList(),
    // AI
    val prediction: ActivityPrediction? = null,
    val modelLoaded: Boolean = false,
    val modelError: Boolean = false,
    val inputShape: String = "",
    val outputShape: String = "",
    val windowFill: Int = 0,
    val demo: DemoSignal = DemoSignal.OFF,
    val anomalyCount: Int = 0,
    // Останні 5 записів БД
    val latestRecords: List<SensorRecord> = emptyList(),
    // Зв'язок
    val online: Boolean = true,
    val syncStatus: SyncStatus = SyncStatus.IDLE,
    val cloudLink: CloudLinkState = CloudLinkState.NOT_CONFIGURED,
    val pendingCount: Int = 0,
    val ble: ConnectionState = ConnectionState.Disconnected,
    // Актуатори
    val torchOn: Boolean = false,
)

sealed interface DashboardIntent {
    data class SetDemo(val demo: DemoSignal) : DashboardIntent
    data object ToggleTorch : DashboardIntent
    data object Vibrate : DashboardIntent
    data object Siren : DashboardIntent
    data class Relay(val on: Boolean) : DashboardIntent
    data object ConnectRelay : DashboardIntent
    data object SyncNow : DashboardIntent
}
