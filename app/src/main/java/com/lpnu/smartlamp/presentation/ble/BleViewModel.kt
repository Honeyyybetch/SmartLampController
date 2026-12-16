package com.lpnu.smartlamp.presentation.ble

import androidx.lifecycle.viewModelScope
import com.lpnu.smartlamp.core.Logger
import com.lpnu.smartlamp.domain.model.ble.BleChannel
import com.lpnu.smartlamp.domain.model.ble.BleDevice
import com.lpnu.smartlamp.domain.model.ble.BleLogEntry
import com.lpnu.smartlamp.domain.model.ble.BleProfile
import com.lpnu.smartlamp.domain.model.ble.LogDirection
import com.lpnu.smartlamp.domain.model.ble.isLinkUp
import com.lpnu.smartlamp.domain.repository.BleRepository
import com.lpnu.smartlamp.domain.system.SmartSystem
import com.lpnu.smartlamp.presentation.common.mvi.MviViewModel
import com.lpnu.smartlamp.presentation.common.mvi.UiEffect
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Л.Р. №2. BLE-хаб: сканування, підключення до віртуального реле, обмін Read/Write/Notify. */
class BleViewModel(
    private val ble: BleRepository,
    private val system: SmartSystem,
    private val logger: Logger,
) : MviViewModel<BleUiState, BleIntent, UiEffect>(BleUiState()) {

    private var scanJob: Job? = null

    init {
        viewModelScope.launch { ble.connectionState.collect { c -> setState { copy(connection = c) } } }
        viewModelScope.launch { ble.log.collect { append(it) } }
        viewModelScope.launch {
            ble.notifications.collect { payload ->
                BleProfile.parseStatus(payload)?.let { status -> setState { copy(lastStatus = status) } }
            }
        }
        // Л.Р. №1 -> №2: кожна зміна рівня лампи -> телеметрія на хаб
        viewModelScope.launch {
            system.state.distinctUntilChangedBy { it.reading.level }.collect { s ->
                setState { copy(lamp = s.reading) }
                if (currentState.autoSync && currentState.connection.isLinkUp) sendTelemetry()
            }
        }
    }

    override fun onIntent(intent: BleIntent) {
        when (intent) {
            BleIntent.StartScan -> startScan()
            is BleIntent.Connect -> connect(intent.device)
            BleIntent.Disconnect -> viewModelScope.launch {
                ble.disconnect()
                setState { copy(lastStatus = null) }
            }
            is BleIntent.SendCommand -> send(intent.command)
            BleIntent.ReadStatus -> viewModelScope.launch { ble.readStatus() }
            BleIntent.ToggleInterference -> {
                val enabled = !currentState.interference
                ble.setInterference(enabled)
                setState { copy(interference = enabled) }
            }
            BleIntent.ToggleAutoSync -> {
                setState { copy(autoSync = !autoSync) }
                if (currentState.autoSync && currentState.connection.isLinkUp) sendTelemetry()
            }
            BleIntent.ClearLog -> setState { copy(log = emptyList()) }
            is BleIntent.PermissionsResult -> onPermissions(intent.granted)
        }
    }

    private fun startScan() {
        if (scanJob?.isActive == true) return
        scanJob = viewModelScope.launch {
            setState { copy(isScanning = true, devices = emptyList()) }
            sys("startScan(): фільтр за сервісом ${BleProfile.SERVICE_UUID}")
            try {
                ble.scan().collect { device ->
                    setState { if (devices.any { it.address == device.address }) this else copy(devices = devices + device) }
                    sys("onScanResult: ${device.name} (${device.address}), RSSI ${device.rssi} дБм")
                }
                sys("stopScan(): знайдено пристроїв — ${currentState.devices.size}")
            } finally {
                setState { copy(isScanning = false) }
            }
        }
    }

    private fun connect(device: BleDevice) {
        if (scanJob?.isActive == true) {
            scanJob?.cancel()
            sys("stopScan(): зупинено перед підключенням")
        }
        viewModelScope.launch {
            ble.connect(device)
                .onSuccess {
                    sendEffect(UiEffect.ShowMessage("Підключено до ${device.name}"))
                    ble.readStatus()
                    if (currentState.autoSync) sendTelemetry()
                }
                .onFailure {
                    logger.e(TAG, "connect", it)
                    sendEffect(UiEffect.ShowMessage("Не вдалося підключитися до ${device.name}"))
                }
        }
    }

    private fun send(command: String) {
        val data = command.trim()
        if (data.isEmpty()) return
        viewModelScope.launch {
            ble.send(data).onFailure { sendEffect(UiEffect.ShowMessage("Команду не доставлено: зв'язок нестабільний")) }
        }
    }

    private fun sendTelemetry() {
        val lamp = currentState.lamp
        val packet = BleProfile.telemetry(lamp.level.name, lamp.level.brightness, lamp.tiltDeg.roundToInt())
        viewModelScope.launch { ble.send(packet, BleChannel.TELEMETRY) }
    }

    private fun onPermissions(granted: Boolean) {
        if (granted && currentState.permissionsGranted) return
        setState { copy(permissionsGranted = granted) }
        if (granted) {
            sys("Дозволи BLUETOOTH_SCAN, BLUETOOTH_CONNECT, ACCESS_FINE_LOCATION надано")
        } else {
            sys("Дозволи не надано — працює лише Mock-режим")
            sendEffect(UiEffect.ShowMessage("Дозволи Bluetooth не надано: використовується віртуальний пристрій"))
        }
    }

    private fun sys(text: String) {
        append(BleLogEntry(System.currentTimeMillis(), LogDirection.SYS, text))
        logger.d(TAG, "SYS | $text")
    }

    private fun append(entry: BleLogEntry) {
        setState { copy(log = (log + entry).takeLast(MAX_LOG_LINES)) }
    }

    companion object {
        const val TAG = "SmartLampBLE"
        private const val MAX_LOG_LINES = 80
    }
}
