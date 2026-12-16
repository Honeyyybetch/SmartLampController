package com.lpnu.smartlamp.domain.usecase

import com.lpnu.smartlamp.core.AppError
import com.lpnu.smartlamp.core.AppException
import com.lpnu.smartlamp.core.NoOpLogger
import com.lpnu.smartlamp.domain.logic.AlarmSettingsInput
import com.lpnu.smartlamp.domain.logic.ScenarioInput
import com.lpnu.smartlamp.domain.model.AccelReading
import com.lpnu.smartlamp.domain.model.ActivityPrediction
import com.lpnu.smartlamp.domain.model.ActivityState
import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.Comparison
import com.lpnu.smartlamp.domain.model.LampLevel
import com.lpnu.smartlamp.domain.model.LampReading
import com.lpnu.smartlamp.domain.model.ScenarioAction
import com.lpnu.smartlamp.domain.model.ScenarioMetric
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.domain.model.SensorSnapshot
import com.lpnu.smartlamp.domain.model.SystemState
import com.lpnu.smartlamp.domain.model.ble.BleChannel
import com.lpnu.smartlamp.fakes.FakeActuators
import com.lpnu.smartlamp.fakes.FakeBle
import com.lpnu.smartlamp.fakes.FakeClassifier
import com.lpnu.smartlamp.fakes.FakeCloud
import com.lpnu.smartlamp.fakes.FakeHistory
import com.lpnu.smartlamp.fakes.FakeSettings
import com.lpnu.smartlamp.fakes.TestDispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCasesTest {

    // ---------------------------------------------------------------- ProcessSensorReading
    @Test
    fun processReadingComputesTiltAndLevel() {
        val uc = ProcessSensorReadingUseCase()
        val s = AlarmSettings(smoothingPercent = 0)
        val r = uc(SensorSnapshot(AccelReading(0f, 9.81f, 0f), 0.5f), LampReading(maxRangeCm = 5f), s, 10)
        assertEquals(0f, r.tiltDeg, 0.5f)
        assertEquals(LampLevel.BRIGHT, r.level)
        assertEquals(10L, r.timestamp)
        val tipped = uc(SensorSnapshot(AccelReading(0f, 0f, 9.81f), null), r, s, 20)
        assertEquals(LampLevel.SAFETY_OFF, tipped.level)
        assertEquals(0.5f, tipped.distanceCm!!, 1e-6f)   // відстань лишилась з попереднього знімка
        uc.reset()
    }

    @Test
    fun processReadingFiltersSpike() {
        val uc = ProcessSensorReadingUseCase()
        val s = AlarmSettings(smoothingPercent = 80)
        val r1 = uc(SensorSnapshot(AccelReading(0f, 9.81f, 0f), null), LampReading(), s, 0)
        val r2 = uc(SensorSnapshot(AccelReading(0f, 0f, 9.81f), null), r1, s, 10)   // одиночний стрибок на 90°
        assertTrue(r2.rawTiltDeg > 80f)
        assertTrue(r2.tiltDeg < 45f)        // після фільтра — без тривоги
    }

    @Test
    fun processReadingWithoutAccel() {
        val r = ProcessSensorReadingUseCase()(SensorSnapshot(null, 3f), LampReading(maxRangeCm = 5f), AlarmSettings(), 0)
        assertEquals(0f, r.magnitude, 0f)
        assertEquals(LampLevel.DIM, r.level)
    }

    // ---------------------------------------------------------------- ClassifyActivity
    @Test
    fun classifyNeedsModelAndFullWindow() = runBlocking {
        val model = FakeClassifier(floatArrayOf(0f, 0.9f, 0.1f, 0f))
        var t = 0L
        val uc = ClassifyActivityUseCase({ model }, TestDispatchers, NoOpLogger) { t.also { t += 3 } }
        assertNull(uc())                                   // модель ще не завантажена
        assertTrue(uc.load().isSuccess)
        assertTrue(uc.load().isSuccess)                    // повторне завантаження — нічого не робить
        assertTrue(uc.isLoaded)
        assertEquals(listOf(1, 77), uc.inputShape)
        assertEquals(listOf(1, 4), uc.outputShape)
        repeat(19) { uc.add(0f, 9.81f, 0f) }
        assertNull(uc())                                   // вікно ще не повне
        uc.add(0f, 9.81f, 0f)
        assertEquals(20, uc.windowFill)
        val p = uc()!!
        assertEquals(ActivityState.WALKING, p.state)
        assertEquals(3L, p.inferenceMs)
        assertEquals(77, model.lastInputSize)
        uc.clear()
        assertEquals(0, uc.windowFill)
        uc.close()
        assertTrue(model.closed)
        assertFalse(uc.isLoaded)
    }

    @Test
    fun classifyModelLoadFailure() = runBlocking {
        val uc = ClassifyActivityUseCase({ error("file missing") }, TestDispatchers, NoOpLogger)
        val r = uc.load()
        assertTrue(r.isFailure)
        assertEquals(AppError.ModelUnavailable, (r.exceptionOrNull() as AppException).error)
        assertTrue(uc.inputShape.isEmpty())
    }

    // ---------------------------------------------------------------- EvaluateSystemState
    @Test
    fun systemStateRules() {
        val uc = EvaluateSystemStateUseCase()
        fun p(s: ActivityState, c: Float = 0.95f) = ActivityPrediction(s, c, listOf(), 0)
        assertEquals(SystemState.NORMAL, uc(false, null, false))
        assertEquals(SystemState.CRITICAL, uc(true, null, false))
        assertEquals(SystemState.CRITICAL, uc(false, p(ActivityState.ANOMALY), false))
        assertEquals(SystemState.NORMAL, uc(false, p(ActivityState.ANOMALY, 0.5f), false))
        assertEquals(SystemState.WARNING, uc(false, p(ActivityState.RUNNING), false))
        assertEquals(SystemState.WARNING, uc(false, null, true))
    }

    // ---------------------------------------------------------------- RecordReading
    @Test
    fun recordRespectsPolicy() = runBlocking {
        val history = FakeHistory()
        val uc = RecordReadingUseCase(history)
        assertNotNull(uc(SensorRecord(timestamp = 1000, sensorValue = 10f, actionTriggered = false), fast = false))
        assertNull(uc(SensorRecord(timestamp = 1300, sensorValue = 10.5f, actionTriggered = false), fast = false))
        assertNotNull(uc(SensorRecord(timestamp = 1300, sensorValue = 10.5f, actionTriggered = false), fast = true))
        uc.reset()
        assertNotNull(uc(SensorRecord(timestamp = 1301, sensorValue = 10.5f, actionTriggered = false), fast = false))
        assertEquals(3, history.records.size)
    }

    // ---------------------------------------------------------------- SyncPendingRecords
    @Test
    fun syncUploadsAndMarksRecords() = runBlocking {
        val history = FakeHistory()
        repeat(3) { history.save(SensorRecord(timestamp = it.toLong(), sensorValue = 1f, actionTriggered = false)) }
        val cloud = FakeCloud()
        val out = SyncPendingRecordsUseCase(history, cloud)(online = true)
        assertEquals(3, out.sent)
        assertEquals("-key3", out.lastKey)
        assertNotNull(out.lastPayload)
        assertTrue(history.records.all { it.synced })
        assertEquals(0, SyncPendingRecordsUseCase(history, cloud)(online = true).sent)
    }

    @Test
    fun syncKeepsDataWhenOfflineOrNotConfigured() = runBlocking {
        val history = FakeHistory()
        history.save(SensorRecord(timestamp = 1, sensorValue = 1f, actionTriggered = false))
        assertEquals(AppError.NoInternet, SyncPendingRecordsUseCase(history, FakeCloud())(online = false).error)
        assertEquals(AppError.CloudNotConfigured, SyncPendingRecordsUseCase(history, FakeCloud(isConfigured = false))(online = true).error)
        assertFalse(history.records.first().synced)
    }

    @Test
    fun syncPartialFailureMarksOnlySent() = runBlocking {
        val history = FakeHistory()
        repeat(3) { history.save(SensorRecord(timestamp = it.toLong(), sensorValue = 1f, actionTriggered = false)) }
        val cloud = FakeCloud().apply { failAfter = 1 }
        val out = SyncPendingRecordsUseCase(history, cloud)(online = true)
        assertEquals(1, out.sent)
        assertEquals(1, out.failed)
        assertTrue(out.error!!.isTechnical)
        assertEquals(1, history.records.count { it.synced })
    }

    // ---------------------------------------------------------------- ExecuteAction / ConnectRelay
    @Test
    fun actionsUseActuatorsAndBle() = runBlocking {
        val act = FakeActuators(isTorchVirtual = false, hasVibrator = true)
        val ble = FakeBle(connected = true)
        val uc = ExecuteActionUseCase(act, ble)
        assertTrue(uc(ScenarioAction.VIBRATE).ok)
        assertTrue(uc(ScenarioAction.SIREN).ok)
        assertTrue(uc(ScenarioAction.TORCH_ON).text.contains("CameraManager"))
        assertTrue(uc(ScenarioAction.RELAY_OFF).ok)
        assertTrue(uc(ScenarioAction.NOTIFY).ok)
        assertTrue(uc.sendRelay(true).ok)
        assertEquals(listOf("RELAY=OFF" to BleChannel.COMMAND, "RELAY=ON" to BleChannel.COMMAND), ble.sent)
        assertEquals(1, act.vibrations)
    }

    @Test
    fun actionsWithoutHardware() = runBlocking {
        val uc = ExecuteActionUseCase(FakeActuators(), FakeBle(connected = false))
        assertFalse(uc(ScenarioAction.VIBRATE).ok)
        assertTrue(uc(ScenarioAction.TORCH_ON).text.contains("віртуальний"))
        assertFalse(uc(ScenarioAction.RELAY_OFF).ok)
        val failing = FakeBle(connected = true).apply { failSend = true }
        assertFalse(ExecuteActionUseCase(FakeActuators(), failing).sendRelay(false).ok)
    }

    @Test
    fun connectRelay() = runBlocking {
        val ble = FakeBle()
        val r = ConnectRelayUseCase(ble)()
        assertTrue(r.getOrThrow().contains("LPNU-SmartRelay-22"))
        assertEquals("Реле вже підключено", ConnectRelayUseCase(ble)().getOrThrow())
        val empty = FakeBle().apply { devices = emptyList() }
        assertTrue(ConnectRelayUseCase(empty)().isFailure)
    }

    // ---------------------------------------------------------------- Settings
    @Test
    fun saveAlarmSettingsOnlyWhenValid() = runBlocking {
        val repo = FakeSettings()
        val uc = SaveAlarmSettingsUseCase(repo)
        assertFalse(uc(AlarmSettingsInput("abc", "40", "3", "60", "300")).isValid)
        assertEquals(45f, repo.alarmSettings.value.alarmOnDeg, 0f)
        assertTrue(uc(AlarmSettingsInput("30", "20", "3", "60", "300")).isValid)
        assertEquals(30f, repo.alarmSettings.value.alarmOnDeg, 0f)
        uc.reset()
        assertEquals(AlarmSettings(), repo.alarmSettings.value)
    }

    @Test
    fun manageScenarios() = runBlocking {
        val repo = FakeSettings()
        val uc = ManageScenariosUseCase(repo)
        val input = ScenarioInput("Струс", ScenarioMetric.ACCELERATION, Comparison.GREATER, "10", ScenarioAction.VIBRATE, "5")
        assertTrue(uc.add(input).isValid)
        assertFalse(uc.add(input).isValid)            // така назва вже є
        val id = repo.scenarios.value.single().id
        uc.toggle(id)
        assertFalse(repo.scenarios.value.single().enabled)
        uc.delete(id)
        assertTrue(repo.scenarios.value.isEmpty())
    }
}
