package com.lpnu.smartlamp.presentation.analytics

import com.lpnu.smartlamp.domain.model.SensorRecord

/** Л.Р. №5. State екрана «Аналітика». */
data class AnalyticsUiState(
    val records: List<SensorRecord> = emptyList(),   // останні 50 точок графіка
    val totalCount: Int = 0,
    val unsyncedCount: Int = 0,
    val alarmsLastHour: Int = 0,
    val lastAlarms: List<SensorRecord> = emptyList(),
    val recording: Boolean = true,
    val fastMode: Boolean = false,
    val currentValue: Float = 0f,
    val currentAlarm: Boolean = false,
    val thresholdDeg: Float = 45f,
)

sealed interface AnalyticsIntent {
    data object ToggleRecording : AnalyticsIntent
    data object ClearHistory : AnalyticsIntent
}
