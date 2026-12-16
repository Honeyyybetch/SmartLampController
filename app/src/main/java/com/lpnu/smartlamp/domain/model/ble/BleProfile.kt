package com.lpnu.smartlamp.domain.model.ble


import java.util.UUID

/**
 * GATT-профіль віртуального IoT-пристрою «LPNU-SmartRelay-22» (розумне реле / смарт-хаб лампи).
 *
 * Сервіс:            6c616d70-0022-4c50-9000-000000000001   («6c616d70» = "lamp" у HEX, 0022 — варіант)
 *  ├─ STATUS          ...0002   Read + Notify  — стан пристрою: реле, рівень, батарея
 *  ├─ COMMAND         ...0003   Write          — команди з телефона на пристрій
 *  └─ TELEMETRY       ...0004   Write No Resp. — телеметрія лампи з Л.Р. №1 для хаба
 * Дескриптор CCCD     0x2902                   — вмикає Notify для STATUS
 */
object BleProfile {
    const val DEVICE_NAME = "LPNU-SmartRelay-22"
    const val DEVICE_ADDRESS = "C0:FF:EE:22:00:01"

    val SERVICE_UUID: UUID = UUID.fromString("6c616d70-0022-4c50-9000-000000000001")
    val STATUS_CHAR_UUID: UUID = UUID.fromString("6c616d70-0022-4c50-9000-000000000002")
    val COMMAND_CHAR_UUID: UUID = UUID.fromString("6c616d70-0022-4c50-9000-000000000003")
    val TELEMETRY_CHAR_UUID: UUID = UUID.fromString("6c616d70-0022-4c50-9000-000000000004")

    /** Стандартний дескриптор Client Characteristic Configuration (Bluetooth SIG). */
    val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    /** Корисне навантаження одного пакета: ATT MTU 23 байти − 3 байти заголовка ATT. */
    const val MAX_PAYLOAD_BYTES = 20

    // ---- Команди, які телефон записує в COMMAND ----
    const val CMD_RELAY_ON = "RELAY=ON"
    const val CMD_RELAY_OFF = "RELAY=OFF"
    const val CMD_GET_STATUS = "GET_STATUS"
    fun cmdLevel(percent: Int) = "LEVEL=$percent"

    /** Пакет телеметрії лампи, наприклад "LAMP=MEDIUM;BR=60;TILT=5". */
    fun telemetry(level: String, brightness: Int, tiltDeg: Int) = "LAMP=$level;BR=$brightness;TILT=$tiltDeg"

    /** Коротка назва характеристики для логів. */
    fun nameOf(uuid: UUID): String = when (uuid) {
        STATUS_CHAR_UUID -> "STATUS"
        COMMAND_CHAR_UUID -> "COMMAND"
        TELEMETRY_CHAR_UUID -> "TELEMETRY"
        CCCD_UUID -> "CCCD"
        else -> uuid.toString()
    }

    /** Розбір відповіді STATUS: "ST:R=1;L=60;B=87" -> {R=1, L=60, B=87}. */
    fun parseStatus(payload: String): Map<String, String>? {
        if (!payload.startsWith("ST:")) return null
        return payload.removePrefix("ST:")
            .split(';')
            .mapNotNull { part ->
                val key = part.substringBefore('=', "")
                val value = part.substringAfter('=', "")
                if (key.isEmpty() || value.isEmpty()) null else key to value
            }
            .toMap()
    }
}

/** Розбиття даних на пакети по 20 байт — так BLE передає довгі повідомлення. */
object BlePacketizer {
    fun split(data: String, maxBytes: Int = BleProfile.MAX_PAYLOAD_BYTES): List<ByteArray> {
        val bytes = data.toByteArray(Charsets.UTF_8)
        if (bytes.isEmpty()) return listOf(ByteArray(0))
        return bytes.toList().chunked(maxBytes).map { it.toByteArray() }
    }
}
