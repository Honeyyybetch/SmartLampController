package com.lpnu.smartlamp.presentation.dashboard

import androidx.lifecycle.viewModelScope
import com.lpnu.smartlamp.domain.model.ScenarioAction
import com.lpnu.smartlamp.domain.repository.BleRepository
import com.lpnu.smartlamp.domain.repository.HistoryRepository
import com.lpnu.smartlamp.domain.system.SmartSystem
import com.lpnu.smartlamp.presentation.common.mvi.MviViewModel
import com.lpnu.smartlamp.presentation.common.mvi.UiEffect
import kotlinx.coroutines.launch

/** Л.Р. №7. Dashboard: стан ML, останні 5 записів БД, статус хмари та BLE, швидке керування. */
class DashboardViewModel(
    private val system: SmartSystem,
    history: HistoryRepository,
    ble: BleRepository,
) : MviViewModel<DashboardUiState, DashboardIntent, UiEffect>(DashboardUiState()) {

    init {
        viewModelScope.launch {
            system.state.collect { s ->
                setState {
                    copy(
                        running = s.running, systemState = s.systemState, alarm = s.alarm, tiltDeg = s.reading.tiltDeg,
                        activeScenarios = s.activeScenarios, prediction = s.prediction, modelLoaded = s.modelLoaded,
                        modelError = s.modelError, inputShape = s.inputShape, outputShape = s.outputShape,
                        windowFill = s.windowFill, demo = s.demo, anomalyCount = s.anomalyCount,
                        online = s.sync.online, syncStatus = s.sync.status, cloudLink = s.cloudLink, torchOn = s.torchOn,
                    )
                }
            }
        }
        viewModelScope.launch {
            history.lastRecords(LATEST_COUNT).collect { list -> setState { copy(latestRecords = list.reversed()) } }
        }
        viewModelScope.launch { history.unsyncedCount().collect { setState { copy(pendingCount = it) } } }
        viewModelScope.launch { ble.connectionState.collect { setState { copy(ble = it) } } }
    }

    override fun onIntent(intent: DashboardIntent) {
        when (intent) {
            is DashboardIntent.SetDemo -> system.setDemo(intent.demo)
            DashboardIntent.ToggleTorch -> system.setManualTorch(!currentState.torchOn)
            DashboardIntent.Vibrate -> system.runAction(ScenarioAction.VIBRATE)
            DashboardIntent.Siren -> system.runAction(ScenarioAction.SIREN)
            is DashboardIntent.Relay -> system.sendRelay(intent.on)
            DashboardIntent.ConnectRelay -> system.connectRelay()
            DashboardIntent.SyncNow -> system.syncNow()
        }
    }

    companion object {
        const val LATEST_COUNT = 5
    }
}
