package com.lpnu.smartlamp.presentation.analytics

import androidx.lifecycle.viewModelScope
import com.lpnu.smartlamp.domain.repository.HistoryRepository
import com.lpnu.smartlamp.domain.repository.SettingsRepository
import com.lpnu.smartlamp.domain.system.SmartSystem
import com.lpnu.smartlamp.presentation.common.mvi.MviViewModel
import com.lpnu.smartlamp.presentation.common.mvi.UiEffect
import kotlinx.coroutines.launch

/** Л.Р. №5. Дані з Room (через Flow) -> графік і статистика. */
class AnalyticsViewModel(
    private val system: SmartSystem,
    history: HistoryRepository,
    settings: SettingsRepository,
) : MviViewModel<AnalyticsUiState, AnalyticsIntent, UiEffect>(AnalyticsUiState()) {

    init {
        viewModelScope.launch { history.lastRecords(CHART_POINTS).collect { setState { copy(records = it) } } }
        viewModelScope.launch { history.totalCount().collect { setState { copy(totalCount = it) } } }
        viewModelScope.launch { history.unsyncedCount().collect { setState { copy(unsyncedCount = it) } } }
        viewModelScope.launch {
            history.alarmCountSince(System.currentTimeMillis() - HOUR_MS).collect { setState { copy(alarmsLastHour = it) } }
        }
        viewModelScope.launch { history.lastAlarms(5).collect { setState { copy(lastAlarms = it) } } }
        viewModelScope.launch { settings.alarmSettings.collect { setState { copy(thresholdDeg = it.alarmOnDeg) } } }
        viewModelScope.launch {
            system.state.collect { s ->
                setState {
                    copy(recording = s.recording, fastMode = s.fastRecording, currentValue = s.reading.tiltDeg, currentAlarm = s.alarm)
                }
            }
        }
    }

    override fun onIntent(intent: AnalyticsIntent) {
        when (intent) {
            AnalyticsIntent.ToggleRecording -> system.setRecording(!currentState.recording)
            AnalyticsIntent.ClearHistory -> system.clearHistory()
        }
    }

    companion object {
        /** Обмеження кількості точок, щоб не перевантажувати рендеринг графіка. */
        const val CHART_POINTS = 50
        private const val HOUR_MS = 60 * 60 * 1000L
    }
}
