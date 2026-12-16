package com.lpnu.smartlamp.domain.repository

import com.lpnu.smartlamp.domain.model.ble.BleChannel
import com.lpnu.smartlamp.domain.model.ble.BleDevice
import com.lpnu.smartlamp.domain.model.ble.BleLogEntry
import com.lpnu.smartlamp.domain.model.ble.ConnectionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/** Л.Р. №2. Bluetooth Interface Layer (Mock-реалізація в data/ble). */
interface BleRepository {
    val connectionState: StateFlow<ConnectionState>
    val log: SharedFlow<BleLogEntry>
    val notifications: SharedFlow<String>

    fun scan(): Flow<BleDevice>
    suspend fun connect(device: BleDevice): Result<Unit>
    suspend fun disconnect()
    suspend fun send(data: String, channel: BleChannel = BleChannel.COMMAND): Result<String>
    suspend fun readStatus(): Result<String>
    fun setInterference(enabled: Boolean)
}
