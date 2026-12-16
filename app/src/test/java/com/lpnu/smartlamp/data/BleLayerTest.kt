package com.lpnu.smartlamp.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.lpnu.smartlamp.data.ble.*
import com.lpnu.smartlamp.domain.model.ble.*
import kotlin.random.Random

/** Тести Bluetooth Interface Layer. Корутини йдуть у віртуальному часі (runTest), тож тести миттєві. */
class BleLayerTest {

    private val relayDevice = BleDevice(BleProfile.DEVICE_NAME, BleProfile.DEVICE_ADDRESS, -58, isSupported = true)

    @Test
    fun scannerFindsVirtualDeviceAfterTwoSeconds() = runTest {
        val start = currentTime
        val first = MockBleScanner().scan().first()
        assertEquals(2_000L, currentTime - start)
        assertEquals(BleProfile.DEVICE_NAME, first.name)
        assertTrue(first.isSupported)
    }

    @Test
    fun scanListContainsVirtualAndForeignDevice() = runTest {
        val devices = MockBleScanner().scan().toList()
        assertEquals(2, devices.size)
        assertEquals(1, devices.count { it.isSupported })
    }

    @Test
    fun connectSendAndDisconnect() = runTest {
        val connector = MockBleConnector(backgroundScope, random = Random(1))
        assertTrue(connector.connect(relayDevice).isSuccess)
        assertTrue(connector.connectionState.value is ConnectionState.Connected)

        assertEquals("ACK:RELAY=ON", connector.sendData(BleProfile.CMD_RELAY_ON).getOrThrow())
        assertEquals("ACK:LEVEL=60", connector.sendData(BleProfile.cmdLevel(60)).getOrThrow())
        assertEquals("ST:R=1;L=60;B=87", connector.readStatus().getOrThrow())

        connector.disconnect()
        assertEquals(ConnectionState.Disconnected, connector.connectionState.value)
        assertTrue(connector.sendData("X").isFailure)
    }

    @Test
    fun unsupportedDeviceIsRejected() = runTest {
        val connector = MockBleConnector(backgroundScope)
        val other = BleDevice("Unknown", "00:11:22:33:44:55", -80, isSupported = false)
        assertTrue(connector.connect(other).isFailure)
        assertEquals(ConnectionState.Disconnected, connector.connectionState.value)
    }

    @Test
    fun relayHandlesCommandsAndTelemetry() {
        val relay = VirtualSmartRelay()
        assertEquals("ERR:UNKNOWN_CMD", relay.handleCommand("FOO"))
        assertEquals("ERR:BAD_VALUE", relay.handleCommand("LEVEL=150"))
        assertEquals("ACK:TLM BR=25", relay.handleTelemetry(BleProfile.telemetry("DIM", 25, 3)))
        assertEquals("ST:R=1;L=25;B=87", relay.statusPayload())
    }

    @Test
    fun longPacketIsSplitInto20ByteChunks() {
        val packets = BlePacketizer.split(BleProfile.telemetry("MEDIUM", 60, 5)) // 24 байти
        assertEquals(2, packets.size)
        assertEquals(20, packets[0].size)
        assertEquals(4, packets[1].size)
    }

    @Test
    fun statusIsParsed() {
        val status = BleProfile.parseStatus("ST:R=1;L=60;B=87")!!
        assertEquals("1", status["R"])
        assertEquals("60", status["L"])
        assertEquals("87", status["B"])
    }
}
