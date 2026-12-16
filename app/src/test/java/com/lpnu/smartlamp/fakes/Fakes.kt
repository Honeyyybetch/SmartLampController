package com.lpnu.smartlamp.fakes

import com.lpnu.smartlamp.core.AppError
import com.lpnu.smartlamp.core.AppException
import com.lpnu.smartlamp.core.Clock
import com.lpnu.smartlamp.core.DispatcherProvider
import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.CloudCommand
import com.lpnu.smartlamp.domain.model.DeviceReport
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.domain.model.SensorSnapshot
import com.lpnu.smartlamp.domain.model.SmartScenario
import com.lpnu.smartlamp.domain.model.ble.BleChannel
import com.lpnu.smartlamp.domain.model.ble.BleDevice
import com.lpnu.smartlamp.domain.model.ble.BleLogEntry
import com.lpnu.smartlamp.domain.model.ble.ConnectionState
import com.lpnu.smartlamp.domain.repository.ActivityClassifier
import com.lpnu.smartlamp.domain.repository.ActuatorRepository
import com.lpnu.smartlamp.domain.repository.BleRepository
import com.lpnu.smartlamp.domain.repository.CloudRepository
import com.lpnu.smartlamp.domain.repository.HistoryRepository
import com.lpnu.smartlamp.domain.repository.NetworkRepository
import com.lpnu.smartlamp.domain.repository.SensorRepository
import com.lpnu.smartlamp.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

object TestDispatchers : DispatcherProvider {
    override val io: CoroutineDispatcher = Dispatchers.Unconfined
    override val default: CoroutineDispatcher = Dispatchers.Unconfined
}

class FakeClock(var time: Long = 1_000_000L) : Clock {
    override fun now(): Long = time
}

class FakeSensors(private val flow: Flow<SensorSnapshot> = emptyFlow()) : SensorRepository {
    override val hasAccelerometer = true
    override val hasProximity = true
    override val proximityMaxRange = 5f
    override fun readings(): Flow<SensorSnapshot> = flow
}

class FakeNetwork(online: Boolean = true) : NetworkRepository {
    val flow = MutableStateFlow(online)
    override val isOnline: Flow<Boolean> = flow
    override fun isOnlineNow(): Boolean = flow.value
}

class FakeHistory : HistoryRepository {
    val records = mutableListOf<SensorRecord>()
    var failWith: Throwable? = null
    private var nextId = 1L
    private val changes = MutableStateFlow(0)

    override fun lastRecords(limit: Int): Flow<List<SensorRecord>> = changes.map { records.takeLast(limit) }
    override fun totalCount(): Flow<Int> = changes.map { records.size }
    override fun unsyncedCount(): Flow<Int> = changes.map { records.count { !it.synced } }
    override fun alarmCountSince(sinceMs: Long): Flow<Int> = changes.map { records.count { it.actionTriggered && it.timestamp >= sinceMs } }
    override fun lastAlarms(limit: Int): Flow<List<SensorRecord>> = changes.map { records.filter { it.actionTriggered }.takeLast(limit) }

    override suspend fun save(record: SensorRecord): Long {
        failWith?.let { throw it }
        val id = nextId++
        records += record.copy(id = id)
        changes.value++
        return id
    }

    override suspend fun unsynced(limit: Int): List<SensorRecord> = records.filter { !it.synced }.take(limit)
    override suspend fun markSynced(ids: List<Long>) {
        records.replaceAll { if (it.id in ids) it.copy(synced = true) else it }
        changes.value++
    }
    override suspend fun deleteOlderThan(beforeMs: Long): Int {
        val before = records.size
        records.removeAll { it.timestamp < beforeMs }
        return before - records.size
    }
    override suspend fun clear() {
        records.clear()
        changes.value++
    }
}

class FakeCloud(override val isConfigured: Boolean = true) : CloudRepository {
    override val baseUrl = "https://demo.firebasedatabase.app/"
    override val deviceId = "lamp-test"
    val uploaded = mutableListOf<SensorRecord>()
    val reports = mutableListOf<DeviceReport>()
    var failAfter: Int = Int.MAX_VALUE
    var control: CloudCommand? = null
    var putCalls = 0
    var stream: Flow<CloudCommand> = emptyFlow()

    override suspend fun upload(record: SensorRecord): Result<String> =
        if (uploaded.size >= failAfter) Result.failure(AppException(AppError.Technical("HTTP 500")))
        else { uploaded += record; Result.success("-key${uploaded.size}") }

    override suspend fun getControl(): Result<CloudCommand?> = Result.success(control)
    override suspend fun putControl(command: CloudCommand): Result<CloudCommand> { putCalls++; control = command; return Result.success(command) }
    override suspend fun reportStatus(report: DeviceReport): Result<Unit> { reports += report; return Result.success(Unit) }
    override fun controlStream(): Flow<CloudCommand> = stream
    override fun preview(record: SensorRecord): String = "{\"value\":${record.sensorValue}}"
}

class FakeActuators(override val isTorchVirtual: Boolean = true, override val hasVibrator: Boolean = false) : ActuatorRepository {
    private val torch = MutableStateFlow(false)
    override val torchOn: StateFlow<Boolean> = torch
    var vibrations = 0
    var sirens = 0
    var released = false
    override fun setTorch(on: Boolean): Boolean { torch.value = on; return !isTorchVirtual }
    override fun vibrate(): Boolean { vibrations++; return hasVibrator }
    override fun playSiren(): Boolean { sirens++; return true }
    override fun release() { released = true }
}

class FakeBle(connected: Boolean = false) : BleRepository {
    val device = BleDevice("LPNU-SmartRelay-22", "C0:FF:EE:22:00:01", -58, isSupported = true)
    private val state = MutableStateFlow<ConnectionState>(if (connected) ConnectionState.Connected(device) else ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = state
    override val log: SharedFlow<BleLogEntry> = MutableSharedFlow()
    override val notifications: SharedFlow<String> = MutableSharedFlow()
    val sent = mutableListOf<Pair<String, BleChannel>>()
    var devices: List<BleDevice> = listOf(BleDevice("Other", "AA", -80, false), device)
    var interferenceOn = false
    var failSend = false

    override fun scan(): Flow<BleDevice> = flowOf(*devices.toTypedArray())
    override suspend fun connect(device: BleDevice): Result<Unit> { state.value = ConnectionState.Connected(device); return Result.success(Unit) }
    override suspend fun disconnect() { state.value = ConnectionState.Disconnected }
    override suspend fun send(data: String, channel: BleChannel): Result<String> {
        if (failSend) return Result.failure(IllegalStateException("lost"))
        sent += data to channel
        return Result.success("ACK:$data")
    }
    override suspend fun readStatus(): Result<String> = Result.success("ST:R=1;L=60;B=87")
    override fun setInterference(enabled: Boolean) { interferenceOn = enabled }
}

class FakeSettings(
    alarm: AlarmSettings = AlarmSettings(),
    scenarios: List<SmartScenario> = emptyList(),
) : SettingsRepository {
    private val alarmFlow = MutableStateFlow(alarm)
    private val scenarioFlow = MutableStateFlow(scenarios)
    override val alarmSettings: StateFlow<AlarmSettings> = alarmFlow
    override val scenarios: StateFlow<List<SmartScenario>> = scenarioFlow
    override suspend fun saveAlarmSettings(settings: AlarmSettings) { alarmFlow.value = settings }
    override suspend fun saveScenarios(scenarios: List<SmartScenario>) { scenarioFlow.value = scenarios }
}

/** Модель-заглушка: повертає задані ймовірності. */
class FakeClassifier(var output: FloatArray = floatArrayOf(1f, 0f, 0f, 0f)) : ActivityClassifier {
    override val inputShape = listOf(1, 77)
    override val outputShape = listOf(1, 4)
    var lastInputSize = 0
    var closed = false
    override fun predict(features: FloatArray): FloatArray { lastInputSize = features.size; return output }
    override fun close() { closed = true }
}
