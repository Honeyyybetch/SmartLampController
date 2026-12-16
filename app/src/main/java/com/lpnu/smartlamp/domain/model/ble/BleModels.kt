package com.lpnu.smartlamp.domain.model.ble

/** Пристрій, знайдений під час сканування. */
data class BleDevice(
    val name: String,
    val address: String,
    val rssi: Int,               // рівень сигналу, дБм (чим ближче до 0 — тим краще)
    val isSupported: Boolean,    // чи має пристрій наш GATT-сервіс
)

/**
 * Скінченний автомат станів з'єднання (State Machine):
 * Disconnected -> Connecting -> DiscoveringServices -> Connected <-> Transferring
 *                                                     Connected -> Reconnecting -> Connected / Disconnected
 */
sealed interface ConnectionState {
    /** Назва стану англійською — для індикатора Connected / Disconnected. */
    val title: String

    data object Disconnected : ConnectionState {
        override val title: String get() = "Disconnected"
    }

    data class Connecting(val device: BleDevice) : ConnectionState {
        override val title: String get() = "Connecting"
    }

    data class DiscoveringServices(val device: BleDevice) : ConnectionState {
        override val title: String get() = "Discovering services"
    }

    data class Connected(val device: BleDevice) : ConnectionState {
        override val title: String get() = "Connected"
    }

    data class Transferring(val device: BleDevice) : ConnectionState {
        override val title: String get() = "Data transfer"
    }

    data class Reconnecting(val device: BleDevice, val attempt: Int) : ConnectionState {
        override val title: String get() = "Reconnecting ($attempt)"
    }
}

/** Пристрій, з яким зараз є зв'язок (або null). */
val ConnectionState.deviceOrNull: BleDevice?
    get() = when (this) {
        ConnectionState.Disconnected -> null
        is ConnectionState.Connecting -> device
        is ConnectionState.DiscoveringServices -> device
        is ConnectionState.Connected -> device
        is ConnectionState.Transferring -> device
        is ConnectionState.Reconnecting -> device
    }

/** Чи можна зараз обмінюватися даними. */
val ConnectionState.isLinkUp: Boolean
    get() = this is ConnectionState.Connected || this is ConnectionState.Transferring

/** Напрям повідомлення в терміналі: TX — відправлено, RX — отримано, SYS — службове, ERR — помилка. */
enum class LogDirection { TX, RX, SYS, ERR }

data class BleLogEntry(val timeMs: Long, val direction: LogDirection, val text: String)

/** Пакет втрачено через перешкоди (імітація). */
class PacketLostException(message: String) : Exception(message)

/** Канал (GATT-характеристика), у який пишуться дані. */
enum class BleChannel { COMMAND, TELEMETRY }
