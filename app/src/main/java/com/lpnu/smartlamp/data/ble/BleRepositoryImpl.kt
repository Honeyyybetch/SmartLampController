package com.lpnu.smartlamp.data.ble

import com.lpnu.smartlamp.domain.model.ble.BleChannel
import com.lpnu.smartlamp.domain.model.ble.BleDevice
import com.lpnu.smartlamp.domain.model.ble.BleLogEntry
import com.lpnu.smartlamp.domain.model.ble.BleProfile
import com.lpnu.smartlamp.domain.model.ble.ConnectionState
import com.lpnu.smartlamp.domain.repository.BleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Л.Р. №2. Реалізація BleRepository поверх Mock-сканера і Mock-конектора.
 * Один екземпляр на весь додаток (Koin single): екран BLE і SmartSystem працюють з тим самим з'єднанням.
 */
class BleRepositoryImpl(
    private val scanner: IBleScanner,
    private val connector: IBleConnector,
) : BleRepository {
    override val connectionState: StateFlow<ConnectionState> get() = connector.connectionState
    override val log: SharedFlow<BleLogEntry> get() = connector.log
    override val notifications: SharedFlow<String> get() = connector.notifications

    override fun scan(): Flow<BleDevice> = scanner.scan()
    override suspend fun connect(device: BleDevice): Result<Unit> = connector.connect(device)
    override suspend fun disconnect() = connector.disconnect()

    override suspend fun send(data: String, channel: BleChannel): Result<String> = connector.sendData(
        data,
        when (channel) {
            BleChannel.COMMAND -> BleProfile.COMMAND_CHAR_UUID
            BleChannel.TELEMETRY -> BleProfile.TELEMETRY_CHAR_UUID
        },
    )

    override suspend fun readStatus(): Result<String> = connector.readStatus()

    override fun setInterference(enabled: Boolean) {
        (connector as? ISimulatedLink)?.setInterference(enabled)
    }
}
