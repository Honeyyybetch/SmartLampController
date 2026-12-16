package com.lpnu.smartlamp.data.ble

import com.lpnu.smartlamp.domain.model.ble.*

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import java.util.UUID
import kotlin.random.Random

/**
 * Mock-реалізація BLE-з'єднання з віртуальним пристроєм [VirtualSmartRelay].
 *
 * Імітує все, що відбувається з реальним BluetoothGatt:
 *  - затримки підключення та пошуку сервісів;
 *  - передачу пакетами по 20 байт;
 *  - відповіді пристрою через Notify;
 *  - (за бажанням) радіоперешкоди: втрату пакетів, тайм-аути, обриви зв'язку.
 *
 * Стабільність при перешкодах забезпечують:
 *  - тайм-аут на кожну операцію ([OPERATION_TIMEOUT_MS]);
 *  - повтори з експоненційною затримкою 250 → 500 → 1000 мс ([withRetry]);
 *  - черга GATT-операцій через [gattLock] (BLE не дозволяє дві операції одночасно);
 *  - heartbeat і автоматичне перепідключення ([recover]).
 */
class MockBleConnector(
    private val scope: CoroutineScope,
    private val logcat: (String) -> Unit = {},
    private val random: Random = Random.Default,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : IBleConnector, ISimulatedLink {

    private val _state = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = _state.asStateFlow()

    private val _log = MutableSharedFlow<BleLogEntry>(extraBufferCapacity = 128)
    override val log: SharedFlow<BleLogEntry> = _log.asSharedFlow()

    private val _notifications = MutableSharedFlow<String>(extraBufferCapacity = 16)
    override val notifications: SharedFlow<String> = _notifications.asSharedFlow()

    private val relay = VirtualSmartRelay()

    /** BLE виконує GATT-операції строго по одній — тому всі операції йдуть через м'ютекс. */
    private val gattLock = Mutex()

    private var heartbeatJob: Job? = null

    @Volatile
    private var interference = false

    override fun setInterference(enabled: Boolean) {
        interference = enabled
        log(
            LogDirection.SYS,
            if (enabled) "Перешкоди УВІМКНЕНО: втрата ~35% пакетів, можливі обриви" else "Перешкоди вимкнено",
        )
    }

    // ------------------------------------------------------------------ connect / disconnect

    override suspend fun connect(device: BleDevice): Result<Unit> {
        if (_state.value != ConnectionState.Disconnected) {
            return Result.failure(IllegalStateException("Вже підключено або йде підключення"))
        }
        if (!device.isSupported) {
            log(LogDirection.ERR, "${device.name}: сервіс ${BleProfile.SERVICE_UUID} не знайдено")
            return Result.failure(IllegalArgumentException("Пристрій не підтримує профіль Smart Lamp"))
        }

        for (attempt in 1..MAX_ATTEMPTS) {
            _state.value = ConnectionState.Connecting(device)
            log(LogDirection.SYS, "connectGatt(${device.address}) — спроба $attempt/$MAX_ATTEMPTS")
            delay(CONNECT_DELAY_MS)

            if (interference && random.nextFloat() < CONNECT_FAIL_PROBABILITY) {
                log(LogDirection.ERR, "GATT_ERROR (133): з'єднання не встановлено")
                if (attempt < MAX_ATTEMPTS) delay(backoff(attempt))
                continue
            }

            _state.value = ConnectionState.DiscoveringServices(device)
            log(LogDirection.SYS, "discoverServices()")
            delay(DISCOVERY_DELAY_MS)
            log(LogDirection.SYS, "Знайдено сервіс ${BleProfile.SERVICE_UUID}: STATUS, COMMAND, TELEMETRY")
            log(LogDirection.TX, "[CCCD 0x2902] ENABLE_NOTIFICATION для STATUS")

            _state.value = ConnectionState.Connected(device)
            log(LogDirection.SYS, "Connected: ${device.name}, RSSI ${device.rssi} дБм")
            startHeartbeat(device)
            return Result.success(Unit)
        }

        _state.value = ConnectionState.Disconnected
        log(LogDirection.ERR, "Не вдалося підключитися після $MAX_ATTEMPTS спроб")
        return Result.failure(IllegalStateException("Пристрій недоступний"))
    }

    override suspend fun disconnect() {
        heartbeatJob?.cancel()
        heartbeatJob = null
        val device = _state.value.deviceOrNull ?: return
        log(LogDirection.TX, "disconnect()")
        delay(DISCONNECT_DELAY_MS)
        _state.value = ConnectionState.Disconnected
        log(LogDirection.SYS, "gatt.close(): ${device.name} відключено, ресурси звільнено")
    }

    // ------------------------------------------------------------------ обмін даними

    override suspend fun sendData(data: String, characteristic: UUID): Result<String> {
        val device = linkedDevice() ?: return notConnected()
        val charName = BleProfile.nameOf(characteristic)

        return gattLock.withLock {
            _state.value = ConnectionState.Transferring(device)
            try {
                val reply = withRetry("write $charName") {
                    val packets = BlePacketizer.split(data)
                    packets.forEachIndexed { index, packet ->
                        log(
                            LogDirection.TX,
                            "[$charName] ${index + 1}/${packets.size} (${packet.size} B): ${packet.toString(Charsets.UTF_8)}",
                        )
                        transmitPacket()
                    }
                    // Пристрій обробляє дані та відповідає через Notify
                    val answer = when (characteristic) {
                        BleProfile.COMMAND_CHAR_UUID -> relay.handleCommand(data)
                        BleProfile.TELEMETRY_CHAR_UUID -> relay.handleTelemetry(data)
                        else -> "ERR:NOT_WRITABLE"
                    }
                    delay(RESPONSE_DELAY_MS)
                    answer
                }
                log(LogDirection.RX, "[STATUS notify] $reply")
                _notifications.tryEmit(reply)
                Result.success(reply)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log(LogDirection.ERR, "Запис не вдався: ${e.message}")
                Result.failure(e)
            } finally {
                if (_state.value is ConnectionState.Transferring) _state.value = ConnectionState.Connected(device)
            }
        }
    }

    override suspend fun readStatus(): Result<String> {
        val device = linkedDevice() ?: return notConnected()

        return gattLock.withLock {
            _state.value = ConnectionState.Transferring(device)
            try {
                val value = withRetry("read STATUS") {
                    log(LogDirection.TX, "[STATUS] read request")
                    transmitPacket()
                    relay.statusPayload()
                }
                log(LogDirection.RX, "[STATUS] $value")
                _notifications.tryEmit(value)
                Result.success(value)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log(LogDirection.ERR, "Читання не вдалося: ${e.message}")
                Result.failure(e)
            } finally {
                if (_state.value is ConnectionState.Transferring) _state.value = ConnectionState.Connected(device)
            }
        }
    }

    // ------------------------------------------------------------------ стабільність зв'язку

    /** Виконує операцію з тайм-аутом і повторює її з експоненційною затримкою. */
    private suspend fun <T> withRetry(operation: String, block: suspend () -> T): T {
        var lastError: Exception? = null
        for (attempt in 1..MAX_ATTEMPTS) {
            try {
                return withTimeout(OPERATION_TIMEOUT_MS) { block() }
            } catch (e: TimeoutCancellationException) {
                lastError = e
                log(LogDirection.ERR, "$operation: тайм-аут ${OPERATION_TIMEOUT_MS} мс (спроба $attempt/$MAX_ATTEMPTS)")
            } catch (e: PacketLostException) {
                lastError = e
                log(LogDirection.ERR, "$operation: ${e.message} (спроба $attempt/$MAX_ATTEMPTS)")
            }
            if (attempt < MAX_ATTEMPTS) {
                val wait = backoff(attempt)
                log(LogDirection.SYS, "Повтор через $wait мс")
                delay(wait)
            }
        }
        throw IllegalStateException("$operation: не доставлено після $MAX_ATTEMPTS спроб", lastError)
    }

    /** Передача одного пакета "по радіо". */
    private suspend fun transmitPacket() {
        if (!_state.value.isLinkUp) throw IllegalStateException("з'єднання розірвано")
        delay(PACKET_MIN_MS + random.nextLong(PACKET_JITTER_MS))
        if (interference) {
            val r = random.nextFloat()
            when {
                r < STALL_PROBABILITY -> delay(OPERATION_TIMEOUT_MS) // пристрій не відповідає -> тайм-аут
                r < PACKET_LOSS_PROBABILITY -> throw PacketLostException("пакет втрачено (перешкоди)")
            }
        }
    }

    /** Heartbeat: пристрій періодично шле статус; якщо зв'язок обірвався — перепідключаємося. */
    private fun startHeartbeat(device: BleDevice) {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive) {
                delay(HEARTBEAT_MS)
                if (!gattLock.tryLock()) continue          // зараз іде інша операція
                var linkLost = false
                try {
                    if (_state.value is ConnectionState.Connected) {
                        if (interference && random.nextFloat() < LINK_LOSS_PROBABILITY) {
                            linkLost = true
                        } else {
                            relay.tick()
                            val status = relay.statusPayload()
                            log(LogDirection.RX, "[STATUS notify] $status")
                            _notifications.tryEmit(status)
                        }
                    }
                } finally {
                    gattLock.unlock()
                }
                if (linkLost && !recover(device)) return@launch
            }
        }
    }

    /** Автоматичне перепідключення після обриву зв'язку. */
    private suspend fun recover(device: BleDevice): Boolean {
        log(LogDirection.ERR, "Зв'язок втрачено (supervision timeout)")
        for (attempt in 1..MAX_ATTEMPTS) {
            _state.value = ConnectionState.Reconnecting(device, attempt)
            val wait = backoff(attempt)
            log(LogDirection.SYS, "Автоперепідключення: спроба $attempt/$MAX_ATTEMPTS через $wait мс")
            delay(wait)
            if (random.nextFloat() >= RECONNECT_FAIL_PROBABILITY) {
                _state.value = ConnectionState.Connected(device)
                log(LogDirection.SYS, "Зв'язок відновлено, Notify знову увімкнено")
                return true
            }
            log(LogDirection.ERR, "Спроба $attempt невдала")
        }
        _state.value = ConnectionState.Disconnected
        log(LogDirection.ERR, "Пристрій недоступний — з'єднання закрито")
        return false
    }

    // ------------------------------------------------------------------ допоміжне

    private fun linkedDevice(): BleDevice? = when (val s = _state.value) {
        is ConnectionState.Connected -> s.device
        is ConnectionState.Transferring -> s.device
        else -> null
    }

    private fun <T> notConnected(): Result<T> {
        log(LogDirection.ERR, "Немає з'єднання з пристроєм")
        return Result.failure(IllegalStateException("Немає з'єднання з пристроєм"))
    }

    private fun backoff(attempt: Int): Long = BASE_BACKOFF_MS shl (attempt - 1)

    private fun log(direction: LogDirection, text: String) {
        _log.tryEmit(BleLogEntry(clock(), direction, text))
        logcat("${direction.name.padEnd(3)} | $text")
    }

    companion object {
        const val MAX_ATTEMPTS = 3
        const val CONNECT_DELAY_MS = 800L
        const val DISCOVERY_DELAY_MS = 500L
        const val DISCONNECT_DELAY_MS = 200L
        const val RESPONSE_DELAY_MS = 120L
        const val PACKET_MIN_MS = 60L
        const val PACKET_JITTER_MS = 90L
        const val OPERATION_TIMEOUT_MS = 1_000L
        const val HEARTBEAT_MS = 5_000L
        const val BASE_BACKOFF_MS = 250L

        const val CONNECT_FAIL_PROBABILITY = 0.30f
        const val STALL_PROBABILITY = 0.10f
        const val PACKET_LOSS_PROBABILITY = 0.35f
        const val LINK_LOSS_PROBABILITY = 0.20f
        const val RECONNECT_FAIL_PROBABILITY = 0.40f
    }
}
