package com.lpnu.smartlamp.presentation.preview

import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.CloudCommand
import com.lpnu.smartlamp.domain.model.CloudLinkState
import com.lpnu.smartlamp.domain.model.LampLevel
import com.lpnu.smartlamp.domain.model.SyncStatus
import com.lpnu.smartlamp.domain.model.SystemState
import com.lpnu.smartlamp.domain.model.ble.BleDevice
import com.lpnu.smartlamp.domain.model.ble.BleLogEntry
import com.lpnu.smartlamp.domain.model.ble.ConnectionState
import com.lpnu.smartlamp.domain.model.ble.LogDirection
import com.lpnu.smartlamp.presentation.analytics.AnalyticsUiState
import com.lpnu.smartlamp.presentation.ble.BleUiState
import com.lpnu.smartlamp.presentation.cloud.CloudUiState
import com.lpnu.smartlamp.presentation.control.ControlUiState
import com.lpnu.smartlamp.presentation.dashboard.DashboardUiState
import com.lpnu.smartlamp.presentation.lamp.LampUiState
import com.lpnu.smartlamp.presentation.scenarios.AlarmForm
import com.lpnu.smartlamp.presentation.scenarios.ScenarioForm
import com.lpnu.smartlamp.presentation.scenarios.ScenariosUiState

/** Готові State для @Preview кожного екрана й компонента. */
object PreviewStates {
    val lamp = LampUiState(
        x = 1.2f, y = 9.6f, z = 1.1f, magnitude = 9.8f, tiltDeg = 12f, distanceCm = 2f, maxRangeCm = 5f,
        level = LampLevel.MEDIUM, isListening = true,
    )

    private val relay = BleDevice("LPNU-SmartRelay-22", "C0:FF:EE:22:00:01", -58, isSupported = true)

    val ble = BleUiState(
        devices = listOf(relay, BleDevice("Unknown BLE device", "4A:11:02:9C:00:7E", -81, isSupported = false)),
        connection = ConnectionState.Connected(relay),
        log = listOf(
            BleLogEntry(0, LogDirection.SYS, "connectGatt(C0:FF:EE:22:00:01)"),
            BleLogEntry(1, LogDirection.TX, "[COMMAND] 1/1 (8 B): RELAY=ON"),
            BleLogEntry(2, LogDirection.RX, "[STATUS notify] ACK:RELAY=ON"),
        ),
        lastStatus = mapOf("R" to "1", "L" to "60", "B" to "87"),
        permissionsGranted = true,
        lamp = PreviewData.reading,
    )

    val cloud = CloudUiState(
        configured = true, baseUrl = "https://lr3pmss-default-rtdb.europe-west1.firebasedatabase.app/",
        status = SyncStatus.OK, link = CloudLinkState.LIVE, sentCount = 42, pendingCount = 3, failedCount = 1,
        lastSuccessAt = 1_764_000_000_000L, lastPayloadJson = "{\n  \"value\": 37.0\n}", log = PreviewData.log,
    )

    val control = ControlUiState(
        alarm = true, systemState = SystemState.CRITICAL, tiltDeg = 56f, rawTiltDeg = 60f, torchOn = true,
        actuatorFlash = true, cloud = CloudCommand(ledStatus = true, ledColor = "#2196F3"), link = CloudLinkState.LIVE,
        log = PreviewData.log, thresholds = AlarmSettings(),
    )

    val analytics = AnalyticsUiState(
        records = PreviewData.records, totalCount = 360, unsyncedCount = 4, alarmsLastHour = 2,
        lastAlarms = PreviewData.records.filter { it.actionTriggered }, currentValue = 22f,
    )

    val dashboard = DashboardUiState(
        running = true, systemState = SystemState.WARNING, tiltDeg = 22f, activeScenarios = listOf("Струс лампи"),
        prediction = PreviewData.prediction, modelLoaded = true, inputShape = "[1, 77]", outputShape = "[1, 4]",
        windowFill = 20, latestRecords = PreviewData.records.takeLast(5).reversed(), syncStatus = SyncStatus.OK,
        cloudLink = CloudLinkState.LIVE, pendingCount = 3, ble = ConnectionState.Connected(relay),
    )

    val scenarios = ScenariosUiState(
        alarmForm = AlarmForm(alarmOn = "45", alarmOff = "44", errors = mapOf("alarmOff" to "Має бути менше за поріг тривоги щонайменше на 2°")),
        scenarioForm = ScenarioForm(name = "Струс", threshold = "10"),
        scenarios = PreviewData.scenarios,
    )
}
