package com.lpnu.smartlamp.data.ble

import com.lpnu.smartlamp.domain.model.ble.*

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Mock-сканер: через 2 секунди "знаходить" наш віртуальний IoT-пристрій,
 * трохи пізніше — сторонній пристрій без нашого сервісу (для реалістичності списку).
 */
class MockBleScanner(
    private val discoveryDelayMs: Long = 2_000,
    private val scanWindowMs: Long = 3_000,
) : IBleScanner {

    override fun scan(): Flow<BleDevice> = flow {
        delay(discoveryDelayMs)
        emit(
            BleDevice(
                name = BleProfile.DEVICE_NAME,
                address = BleProfile.DEVICE_ADDRESS,
                rssi = -58,
                isSupported = true,
            )
        )
        delay(OTHER_DEVICE_DELAY_MS)
        emit(
            BleDevice(
                name = "Unknown BLE device",
                address = "4A:1B:7C:90:3E:11",
                rssi = -84,
                isSupported = false,
            )
        )
        // Залишок вікна сканування — ProgressBar ще крутиться
        delay((scanWindowMs - discoveryDelayMs - OTHER_DEVICE_DELAY_MS).coerceAtLeast(0))
    }

    private companion object {
        const val OTHER_DEVICE_DELAY_MS = 400L
    }
}
