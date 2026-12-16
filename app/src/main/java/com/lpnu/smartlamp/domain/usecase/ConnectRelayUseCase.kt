package com.lpnu.smartlamp.domain.usecase

import com.lpnu.smartlamp.domain.model.ble.isLinkUp
import com.lpnu.smartlamp.domain.repository.BleRepository
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withTimeoutOrNull

/** Швидке підключення до віртуального реле з Dashboard: сканування -> перший сумісний пристрій -> connect. */
class ConnectRelayUseCase(private val ble: BleRepository) {
    suspend operator fun invoke(timeoutMs: Long = 6_000): Result<String> {
        if (ble.connectionState.value.isLinkUp) return Result.success("Реле вже підключено")
        val device = withTimeoutOrNull(timeoutMs) { ble.scan().firstOrNull { it.isSupported } }
            ?: return Result.failure(NoSuchElementException("Реле не знайдено"))
        return ble.connect(device).map { "Підключено до ${device.name}" }
    }
}
