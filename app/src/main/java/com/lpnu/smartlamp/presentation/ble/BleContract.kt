package com.lpnu.smartlamp.presentation.ble

import com.lpnu.smartlamp.domain.model.LampReading
import com.lpnu.smartlamp.domain.model.ble.BleDevice
import com.lpnu.smartlamp.domain.model.ble.BleLogEntry
import com.lpnu.smartlamp.domain.model.ble.ConnectionState

/** Л.Р. №2. State екрана «BLE». */
data class BleUiState(
    val isScanning: Boolean = false,
    val devices: List<BleDevice> = emptyList(),
    val connection: ConnectionState = ConnectionState.Disconnected,
    val log: List<BleLogEntry> = emptyList(),
    val lastStatus: Map<String, String>? = null,
    val interference: Boolean = false,
    val autoSync: Boolean = true,
    val permissionsGranted: Boolean = false,
    val lamp: LampReading = LampReading(),
)

sealed interface BleIntent {
    data object StartScan : BleIntent
    data class Connect(val device: BleDevice) : BleIntent
    data object Disconnect : BleIntent
    data class SendCommand(val command: String) : BleIntent
    data object ReadStatus : BleIntent
    data object ToggleInterference : BleIntent
    data object ToggleAutoSync : BleIntent
    data object ClearLog : BleIntent
    data class PermissionsResult(val granted: Boolean) : BleIntent
}
