package com.lpnu.smartlamp.data

import com.lpnu.smartlamp.data.ble.BleRepositoryImpl
import com.lpnu.smartlamp.data.ble.MockBleConnector
import com.lpnu.smartlamp.data.ble.MockBleScanner
import com.lpnu.smartlamp.domain.model.ble.BleChannel
import com.lpnu.smartlamp.domain.model.ble.BleDevice
import com.lpnu.smartlamp.domain.model.ble.BleLogEntry
import com.lpnu.smartlamp.domain.model.ble.BleProfile
import com.lpnu.smartlamp.domain.model.ble.ConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Сценарії «перешкоди в радіоефірі»: повтори, тайм-аути, автоперепідключення. */
class BleInterferenceTest {

    /** Random, що повертає заздалегідь задані числа (детермінований тест). */
    private class ScriptedRandom(vararg values: Float, private val default: Float = 0.99f) : Random() {
        private val queue = ArrayDeque(values.toList())
        override fun nextBits(bitCount: Int): Int = 0
        override fun nextFloat(): Float = queue.removeFirstOrNull() ?: default
        override fun nextLong(until: Long): Long = 0
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val relay = BleDevice(BleProfile.DEVICE_NAME, BleProfile.DEVICE_ADDRESS, -58, isSupported = true)

    @After
    fun tearDown() = scope.cancel()

    private fun collectLog(connector: MockBleConnector): MutableList<BleLogEntry> {
        val list = java.util.Collections.synchronizedList(mutableListOf<BleLogEntry>())
        scope.launch { connector.log.collect { list += it } }
        return list
    }

    @Test
    fun connectFailsAfterThreeAttempts() = runBlocking {
        val c = MockBleConnector(scope, random = ScriptedRandom(default = 0f))
        c.setInterference(true)
        assertTrue(c.connect(relay).isFailure)
        assertEquals(ConnectionState.Disconnected, c.connectionState.value)
    }

    @Test
    fun lostAndStalledPacketsAreRetried() = runBlocking {
        val c = MockBleConnector(scope, random = ScriptedRandom())
        val repo = BleRepositoryImpl(MockBleScanner(), c)
        val log = collectLog(c)
        assertTrue(repo.connect(relay).isSuccess)
        repo.setInterference(true)
        c.setInterference(true)
        // 1-й пакет «завис» (тайм-аут), 2-й втрачено, 3-й дійшов
        val scripted = MockBleConnector(scope, random = ScriptedRandom(0.05f, 0.2f, 0.99f))
        assertTrue(scripted.connect(relay).isSuccess)
        scripted.setInterference(true)
        assertTrue(scripted.sendData("RELAY=ON").isSuccess)
        assertTrue(repo.send("LAMP=DIM;BR=25;TILT=3", BleChannel.TELEMETRY).isSuccess)
        assertTrue(repo.readStatus().isSuccess)
        assertTrue(log.isNotEmpty())
        repo.disconnect()
        assertTrue(repo.send("RELAY=ON").isFailure)       // з'єднання немає
    }

    @Test
    fun allAttemptsLostGivesFailure() = runBlocking {
        val c = MockBleConnector(scope, random = ScriptedRandom(default = 0.2f))
        assertTrue(c.connect(relay).isSuccess)
        c.setInterference(true)
        assertTrue(c.sendData("RELAY=OFF").isFailure)
    }

    @Test
    fun heartbeatLinkLossIsRecovered() = runBlocking {
        // heartbeat: обрив (0.1), перепідключення успішне (0.9)
        val c = MockBleConnector(scope, random = ScriptedRandom(0.1f, 0.9f))
        val log = collectLog(c)
        assertTrue(c.connect(relay).isSuccess)
        c.setInterference(true)
        delay(MockBleConnector.HEARTBEAT_MS + 800)
        assertTrue(c.connectionState.value is ConnectionState.Connected)
        assertTrue(log.any { it.text.contains("відновлено") })
    }

    @Test
    fun heartbeatLinkLossWithoutRecoveryDisconnects() = runBlocking {
        val c = MockBleConnector(scope, random = ScriptedRandom(default = 0.1f))
        assertTrue(c.connect(relay).isSuccess)
        c.setInterference(true)
        delay(MockBleConnector.HEARTBEAT_MS + 2_200)
        assertEquals(ConnectionState.Disconnected, c.connectionState.value)
    }

    @Test
    fun scannerViaRepository() = runBlocking {
        val repo = BleRepositoryImpl(MockBleScanner(discoveryDelayMs = 10, scanWindowMs = 50), MockBleConnector(scope))
        var found = 0
        repo.scan().collect { found++ }
        assertEquals(2, found)
        assertTrue(repo.notifications.replayCache.isEmpty())
    }
}
