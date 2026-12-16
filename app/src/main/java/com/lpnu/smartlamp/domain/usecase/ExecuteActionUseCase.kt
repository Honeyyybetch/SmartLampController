package com.lpnu.smartlamp.domain.usecase

import com.lpnu.smartlamp.domain.model.ScenarioAction
import com.lpnu.smartlamp.domain.model.ble.BleChannel
import com.lpnu.smartlamp.domain.model.ble.isLinkUp
import com.lpnu.smartlamp.domain.repository.ActuatorRepository
import com.lpnu.smartlamp.domain.repository.BleRepository

/**
 * Output (Л.Р. №4 + №2): виконує дію — актуатор смартфона або команда на Mock-IoT реле.
 */
class ExecuteActionUseCase(
    private val actuators: ActuatorRepository,
    private val ble: BleRepository,
) {
    data class Outcome(val ok: Boolean, val text: String)

    suspend operator fun invoke(action: ScenarioAction): Outcome = when (action) {
        ScenarioAction.VIBRATE -> {
            val ok = actuators.vibrate()
            Outcome(ok, if (ok) "Вібрація" else "Вібромотора немає (емулятор)")
        }
        ScenarioAction.SIREN -> {
            val ok = actuators.playSiren()
            Outcome(ok, if (ok) "Сирена 2 с" else "Сирена недоступна")
        }
        ScenarioAction.TORCH_ON -> {
            val hardware = actuators.setTorch(true)
            Outcome(true, if (hardware) "Ліхтарик ON (CameraManager)" else "Ліхтарик ON (віртуальний)")
        }
        ScenarioAction.RELAY_OFF -> sendRelay(on = false)
        ScenarioAction.NOTIFY -> Outcome(true, "Повідомлення користувачу")
    }

    /** Команда на віртуальне реле LPNU-SmartRelay-22 (Л.Р. №2). */
    suspend fun sendRelay(on: Boolean): Outcome {
        if (!ble.connectionState.value.isLinkUp) return Outcome(false, "Реле не підключено — команду не надіслано")
        val command = if (on) RELAY_ON else RELAY_OFF
        val result = ble.send(command, BleChannel.COMMAND)
        return result.fold(
            onSuccess = { Outcome(true, "BLE $command → $it") },
            onFailure = { Outcome(false, "BLE $command не доставлено") },
        )
    }

    companion object {
        const val RELAY_ON = "RELAY=ON"
        const val RELAY_OFF = "RELAY=OFF"
    }
}
