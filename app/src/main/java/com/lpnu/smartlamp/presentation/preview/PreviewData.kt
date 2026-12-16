package com.lpnu.smartlamp.presentation.preview

import com.lpnu.smartlamp.domain.model.ActivityPrediction
import com.lpnu.smartlamp.domain.model.ActivityState
import com.lpnu.smartlamp.domain.model.LampLevel
import com.lpnu.smartlamp.domain.model.LampReading
import com.lpnu.smartlamp.domain.model.LogEntry
import com.lpnu.smartlamp.domain.model.LogSource
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.domain.model.SmartScenario
import com.lpnu.smartlamp.domain.model.SystemState

/** Тестові дані для @Preview (без ViewModel і DI). */
object PreviewData {
    private const val NOW = 1_764_000_000_000L

    val reading = LampReading(
        x = 1.2f, y = 9.6f, z = 1.1f, magnitude = 9.8f, tiltDeg = 12f, rawTiltDeg = 14f,
        distanceCm = 2f, maxRangeCm = 5f, level = LampLevel.MEDIUM, timestamp = NOW,
    )

    val prediction = ActivityPrediction(ActivityState.WALKING, 0.92f, listOf(0.05f, 0.92f, 0.02f, 0.01f), 1)

    val records = List(12) { i ->
        SensorRecord(
            id = i.toLong(),
            timestamp = NOW + i * 1000L,
            sensorValue = 10f + 40f * kotlin.math.sin(i / 2.0).toFloat().coerceAtLeast(0f),
            actionTriggered = i == 4 || i == 5,
            activity = if (i % 3 == 0) "Ходьба" else "Спокій",
            systemState = if (i == 4 || i == 5) SystemState.CRITICAL else SystemState.NORMAL,
            synced = i < 9,
        )
    }

    val log = listOf(
        LogEntry(NOW, LogSource.SYSTEM, "Система запущена"),
        LogEntry(NOW + 1000, LogSource.AI, "Current Activity: Walking (92%)"),
        LogEntry(NOW + 2000, LogSource.AUTO, "Нахил 52° > 45° → ТРИВОГА", ok = false),
        LogEntry(NOW + 3000, LogSource.SYNC, "POST /sensorData → 200 OK: надіслано 5", ok = true),
        LogEntry(NOW + 4000, LogSource.SCENARIO, "«Струс лампи» → Вібрація", ok = true),
    )

    val scenarios = SmartScenario.DEFAULTS
}
