package com.lpnu.smartlamp.data.ble

import com.lpnu.smartlamp.domain.model.ble.*

/**
 * "Прошивка" віртуального пристрою — те, що на реальному IoT-реле виконував би мікроконтролер.
 * Отримує команди з COMMAND / TELEMETRY і формує відповіді для STATUS.
 */
class VirtualSmartRelay {
    var relayOn: Boolean = false
        private set
    var level: Int = 0
        private set
    var battery: Int = 87
        private set
    var lastTelemetry: String = "-"
        private set

    /** Значення характеристики STATUS, напр. "ST:R=1;L=60;B=87" (≤ 20 байт). */
    fun statusPayload(): String = "ST:R=${if (relayOn) 1 else 0};L=$level;B=$battery"

    /** Обробка запису в COMMAND. */
    fun handleCommand(command: String): String = when {
        command == BleProfile.CMD_RELAY_ON -> {
            relayOn = true
            if (level == 0) level = 100
            "ACK:RELAY=ON"
        }
        command == BleProfile.CMD_RELAY_OFF -> {
            relayOn = false
            "ACK:RELAY=OFF"
        }
        command == BleProfile.CMD_GET_STATUS -> statusPayload()
        command.startsWith("LEVEL=") -> {
            val value = command.substringAfter('=').toIntOrNull()
            if (value == null || value !in 0..100) {
                "ERR:BAD_VALUE"
            } else {
                level = value
                relayOn = value > 0
                "ACK:LEVEL=$value"
            }
        }
        else -> "ERR:UNKNOWN_CMD"
    }

    /** Обробка запису в TELEMETRY: хаб "дзеркалить" яскравість лампи. */
    fun handleTelemetry(packet: String): String {
        val fields = packet.split(';').associate { it.substringBefore('=') to it.substringAfter('=', "") }
        val brightness = fields["BR"]?.toIntOrNull() ?: return "ERR:BAD_TELEMETRY"
        lastTelemetry = packet
        level = brightness.coerceIn(0, 100)
        relayOn = level > 0
        return "ACK:TLM BR=$level"
    }

    /** Імітація розряду батареї під час роботи. */
    fun tick() {
        if (battery > 5) battery -= 1
    }
}
