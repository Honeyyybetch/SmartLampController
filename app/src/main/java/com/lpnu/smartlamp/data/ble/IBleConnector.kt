package com.lpnu.smartlamp.data.ble

import com.lpnu.smartlamp.domain.model.ble.*

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

/**
 * Bluetooth Interface Layer — абстракція над BLE-з'єднанням.
 * UI та ViewModel працюють лише з цим інтерфейсом, тому реальну реалізацію
 * (BluetoothGatt) можна підставити замість Mock без змін в інших шарах.
 */
interface IBleConnector {
    /** Поточний стан з'єднання (State Machine). */
    val connectionState: StateFlow<ConnectionState>

    /** Журнал обміну (TX / RX / SYS / ERR) — для терміналу в додатку. */
    val log: SharedFlow<BleLogEntry>

    /** Повідомлення Notify від характеристики STATUS. */
    val notifications: SharedFlow<String>

    /** Підключення до пристрою: connectGatt -> discoverServices -> увімкнення Notify. */
    suspend fun connect(device: BleDevice): Result<Unit>

    /** Розрив з'єднання та звільнення ресурсів (gatt.close()). */
    suspend fun disconnect()

    /**
     * Запис даних у характеристику (за замовчуванням COMMAND).
     * Повертає відповідь пристрою (ACK / ERR), яка приходить через Notify.
     */
    suspend fun sendData(data: String, characteristic: UUID = BleProfile.COMMAND_CHAR_UUID): Result<String>

    /** Читання характеристики STATUS. */
    suspend fun readStatus(): Result<String>
}

/** Сканер BLE-пристроїв. */
interface IBleScanner {
    /** Холодний потік знайдених пристроїв; завершується, коли закінчується вікно сканування. */
    fun scan(): Flow<BleDevice>
}

/** Додаткова можливість Mock-реалізації: імітація радіоперешкод. */
interface ISimulatedLink {
    fun setInterference(enabled: Boolean)
}
