package com.lpnu.smartlamp.domain.system

import com.lpnu.smartlamp.core.AppError
import com.lpnu.smartlamp.core.NoOpLogger
import com.lpnu.smartlamp.domain.model.AccelReading
import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.CloudCommand
import com.lpnu.smartlamp.domain.model.CloudLinkState
import com.lpnu.smartlamp.domain.model.Comparison
import com.lpnu.smartlamp.domain.model.DemoSignal
import com.lpnu.smartlamp.domain.model.LampLevel
import com.lpnu.smartlamp.domain.model.LogSource
import com.lpnu.smartlamp.domain.model.ScenarioAction
import com.lpnu.smartlamp.domain.model.ScenarioMetric
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.domain.model.SensorSnapshot
import com.lpnu.smartlamp.domain.model.SmartScenario
import com.lpnu.smartlamp.domain.model.SyncStatus
import com.lpnu.smartlamp.domain.model.SystemState
import com.lpnu.smartlamp.domain.usecase.ClassifyActivityUseCase
import com.lpnu.smartlamp.domain.usecase.ConnectRelayUseCase
import com.lpnu.smartlamp.domain.usecase.EvaluateSystemStateUseCase
import com.lpnu.smartlamp.domain.usecase.ExecuteActionUseCase
import com.lpnu.smartlamp.domain.usecase.ProcessSensorReadingUseCase
import com.lpnu.smartlamp.domain.usecase.RecordReadingUseCase
import com.lpnu.smartlamp.domain.usecase.SyncPendingRecordsUseCase
import com.lpnu.smartlamp.fakes.FakeActuators
import com.lpnu.smartlamp.fakes.FakeBle
import com.lpnu.smartlamp.fakes.FakeClassifier
import com.lpnu.smartlamp.fakes.FakeClock
import com.lpnu.smartlamp.fakes.FakeCloud
import com.lpnu.smartlamp.fakes.FakeHistory
import com.lpnu.smartlamp.fakes.FakeNetwork
import com.lpnu.smartlamp.fakes.FakeSensors
import com.lpnu.smartlamp.fakes.FakeSettings
import com.lpnu.smartlamp.fakes.TestDispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Наскрізні сценарії Л.Р. №7 на фейкових репозиторіях. */
class SmartSystemTest {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val clock = FakeClock()
    private val history = FakeHistory()
    private val cloud = FakeCloud()
    private val network = FakeNetwork()
    private val actuators = FakeActuators()
    private val ble = FakeBle(connected = true)
    private val model = FakeClassifier()
    private val upright = SensorSnapshot(AccelReading(0f, 9.81f, 0f), 3f)
    private val lying = SensorSnapshot(AccelReading(0f, 0f, 9.81f), 3f)

    private fun system(
        settings: FakeSettings = FakeSettings(AlarmSettings(smoothingPercent = 0, confirmMs = 0)),
        sensors: FakeSensors = FakeSensors(),
        cloudRepo: FakeCloud = cloud,
    ): SmartSystem {
        val classify = ClassifyActivityUseCase({ model }, TestDispatchers, NoOpLogger)
        val execute = ExecuteActionUseCase(actuators, ble)
        return SmartSystem(
            sensors = sensors, network = network, cloud = cloudRepo, actuators = actuators, history = history,
            settings = settings, processReading = ProcessSensorReadingUseCase(), classify = classify,
            evaluateState = EvaluateSystemStateUseCase(), recordReading = RecordReadingUseCase(history),
            syncRecords = SyncPendingRecordsUseCase(history, cloudRepo), executeAction = execute,
            connectRelayUseCase = ConnectRelayUseCase(ble), scope = scope, clock = clock, logger = NoOpLogger,
        )
    }

    private fun events(s: SmartSystem): MutableList<SystemEvent> {
        val list = mutableListOf<SystemEvent>()
        scope.launch { s.events.collect { list += it } }
        return list
    }

    @After
    fun tearDown() = scope.cancel()

    @Test
    fun criticalTiltActivatesActuatorsAndRelay() = runBlocking {
        val s = system()
        val ev = events(s)
        s.process(upright, 0)
        assertEquals(SystemState.NORMAL, s.state.value.systemState)
        s.process(lying, 100)
        val st = s.state.value
        assertTrue(st.alarm)
        assertEquals(SystemState.CRITICAL, st.systemState)
        assertEquals(LampLevel.SAFETY_OFF, st.reading.level)
        assertEquals(1, actuators.vibrations)
        assertEquals(1, actuators.sirens)
        assertTrue(actuators.torchOn.value)
        assertEquals("RELAY=OFF", ble.sent.last().first)
        assertTrue(cloud.reports.any { it.systemState == SystemState.CRITICAL })
        assertTrue(ev.any { it is SystemEvent.Message && it.text.contains("Критичний") })
        // повернули рівно — тривога знімається
        s.process(upright, 200)
        assertFalse(s.state.value.alarm)
        assertEquals(SystemState.NORMAL, s.state.value.systemState)
        assertFalse(actuators.torchOn.value)
    }

    @Test
    fun shortSpikeDoesNotTriggerAlarm() = runBlocking {
        val s = system(FakeSettings(AlarmSettings(smoothingPercent = 0, confirmMs = 300)))
        s.process(upright, 0)
        s.process(lying, 100)          // стрибок
        assertFalse(s.state.value.alarm)
        s.process(upright, 150)        // повернувся — це був шум
        s.process(lying, 400)
        assertFalse(s.state.value.alarm)
        s.process(lying, 800)          // тримається ≥ 300 мс — справжня тривога
        assertTrue(s.state.value.alarm)
    }

    @Test
    fun lowPassFilterDampsSpike() = runBlocking {
        val s = system(FakeSettings(AlarmSettings(smoothingPercent = 80, confirmMs = 0)))
        s.process(upright, 0)
        s.process(lying, 50)
        assertFalse(s.state.value.alarm)
        assertTrue(s.state.value.reading.rawTiltDeg > 80f)
    }

    @Test
    fun userScenarioRuns() = runBlocking {
        val scenario = SmartScenario(1, "Тест", ScenarioMetric.ACCELERATION, Comparison.GREATER, 5f, ScenarioAction.NOTIFY)
        val vib = scenario.copy(id = 2, name = "Віб", action = ScenarioAction.VIBRATE)
        val s = system(FakeSettings(AlarmSettings(smoothingPercent = 0, confirmMs = 0), listOf(scenario, vib)))
        val ev = events(s)
        s.process(upright, 0)
        assertEquals(SystemState.WARNING, s.state.value.systemState)
        assertEquals(listOf("Тест", "Віб"), s.state.value.activeScenarios)
        assertEquals(1, actuators.vibrations)
        assertTrue(ev.any { it is SystemEvent.Message && it.text.contains("Тест") })
        assertTrue(s.state.value.log.any { it.source == LogSource.SCENARIO })
        s.process(upright, 5_000)
        assertTrue(s.state.value.activeScenarios.isEmpty())
    }

    @Test
    fun aiAnomalyIsCritical() = runBlocking {
        val s = system()
        s.start()
        s.process(upright, 0)
        repeat(20) { s.sampleForModel(it * 50L) }
        assertEquals(20, s.state.value.windowFill)
        model.output = floatArrayOf(0f, 0f, 0.95f, 0.05f)
        s.runInference(1_000)
        assertTrue(s.state.value.fastRecording)
        assertEquals(SystemState.WARNING, s.state.value.systemState)
        model.output = floatArrayOf(0f, 0f, 0.02f, 0.98f)
        s.runInference(2_000)
        assertEquals(1, s.state.value.anomalyCount)
        assertEquals(SystemState.CRITICAL, s.state.value.systemState)
        assertTrue(actuators.sirens >= 1)
        s.runInference(3_000)                   // кулдаун 5 с — повторно не рахується
        assertEquals(1, s.state.value.anomalyCount)
        s.stop()
    }

    @Test
    fun demoSignalFeedsModel() {
        val s = system()
        s.setDemo(DemoSignal.RUNNING)
        repeat(5) { s.sampleForModel(clock.now() + it * 50L) }
        assertEquals(DemoSignal.RUNNING, s.state.value.demo)
        assertEquals(5, s.state.value.windowFill)
        s.setDemo(DemoSignal.OFF)
        s.sampleForModel(0)                     // реальних даних ще немає — нічого не додається
        assertEquals(0, s.state.value.windowFill)
    }

    @Test
    fun recordsGoToDatabase() = runBlocking {
        val s = system()
        s.recordTick()                          // ще немає даних акселерометра
        assertTrue(history.records.isEmpty())
        s.process(lying, 0)
        s.recordTick()
        val r = history.records.single()
        assertTrue(r.actionTriggered)
        assertEquals(SystemState.CRITICAL, r.systemState)
        s.setRecording(false)
        clock.time += 5_000
        s.recordTick()
        assertEquals(1, history.records.size)
    }

    @Test
    fun storageFullIsReported() = runBlocking {
        val s = system()
        val ev = events(s)
        history.failWith = com.lpnu.smartlamp.core.AppException(AppError.StorageFull)
        s.process(upright, 0)
        s.recordTick()
        assertTrue(ev.contains(SystemEvent.Error(AppError.StorageFull)))
    }

    @Test
    fun offlineDataIsSyncedAfterReconnect() = runBlocking {
        val s = system()
        network.flow.value = false
        s.start()
        repeat(3) { history.save(SensorRecord(timestamp = it.toLong(), sensorValue = 1f, actionTriggered = false)) }
        s.syncTick()
        assertEquals(SyncStatus.PENDING, s.state.value.sync.status)
        assertTrue(cloud.uploaded.isEmpty())
        network.flow.value = true               // мережа повернулась -> автоматична синхронізація
        assertEquals(3, cloud.uploaded.size)
        assertEquals(SyncStatus.OK, s.state.value.sync.status)
        assertTrue(history.records.all { it.synced })
        s.stop()
    }

    @Test
    fun syncErrorIsReportedOnce() = runBlocking {
        val failing = FakeCloud().apply { failAfter = 0 }
        val s = system(cloudRepo = failing)
        val ev = events(s)
        history.save(SensorRecord(timestamp = 1, sensorValue = 1f, actionTriggered = false))
        s.syncTick()
        s.syncTick()
        assertEquals(SyncStatus.ERROR, s.state.value.sync.status)
        assertEquals(1, ev.count { it is SystemEvent.Error && (it.error as AppError).isTechnical })
        val notConfigured = system(cloudRepo = FakeCloud(isConfigured = false))
        notConfigured.syncTick()
        assertEquals(SyncStatus.NOT_CONFIGURED, notConfigured.state.value.sync.status)
    }

    @Test
    fun cloudCommandsControlTorchAndSiren() = runBlocking {
        val s = system()
        s.onCloudCommand(CloudCommand(ledStatus = false))
        s.onCloudCommand(CloudCommand(ledStatus = true, ledColor = "#2196F3"))
        assertTrue(actuators.torchOn.value)
        assertEquals(CloudLinkState.LIVE, s.state.value.cloudLink)
        s.onCloudCommand(CloudCommand(ledStatus = true, siren = true))
        assertEquals(1, actuators.sirens)
    }

    @Test
    fun cloudStreamStartsAndCreatesControlNode() = runBlocking {
        val streaming = FakeCloud().apply { stream = flowOf(CloudCommand(ledStatus = true)) }
        val s = system(cloudRepo = streaming, sensors = FakeSensors(flowOf(upright)))
        s.start()
        assertEquals(1, streaming.putCalls)
        assertTrue(s.state.value.modelLoaded)
        assertTrue(s.state.value.running)
        assertEquals(CloudLinkState.LIVE, s.state.value.cloudLink)
        s.reconnectCloud()
        s.stop()
        assertFalse(s.state.value.running)
    }

    @Test
    fun manualControlAndIntents() = runBlocking {
        val s = system()
        val ev = events(s)
        s.process(SensorSnapshot(AccelReading(0f, 9.81f, 0f), 0.2f), 0)
        s.toggleLock()
        assertTrue(s.state.value.reading.isLocked)
        s.toggleLock()
        assertFalse(s.state.value.reading.isLocked)
        s.setManualTorch(true)
        assertTrue(actuators.torchOn.value && s.state.value.manualOverride)
        s.setManualOverride(false)
        assertFalse(actuators.torchOn.value)
        s.setAutoMode(false)
        s.process(lying, 100)
        assertFalse(s.state.value.alarm)
        s.toggleLock()                           // аварійний режим — фіксувати не можна
        assertTrue(ev.any { it is SystemEvent.Message && it.text.contains("Не можна") })
        s.setAutoMode(true)
        s.runAction(ScenarioAction.SIREN)
        s.sendRelay(true)
        assertEquals("RELAY=ON", ble.sent.last().first)
        s.clearLog()
        assertTrue(s.state.value.log.isEmpty())
        history.save(SensorRecord(timestamp = 1, sensorValue = 1f, actionTriggered = false))
        s.clearHistory()
        assertTrue(history.records.isEmpty())
        s.syncNow()
    }

    @Test
    fun relayErrorsWhenNotConnected() = runBlocking {
        ble.disconnect()
        val s = system()
        val ev = events(s)
        s.sendRelay(false)
        s.runAction(ScenarioAction.RELAY_OFF)
        assertEquals(2, ev.count { it == SystemEvent.Error(AppError.BleNotConnected) })
        s.connectRelay()
        assertTrue(ev.any { it is SystemEvent.Message && it.text.contains("Підключено") })
    }
}
