package com.lpnu.smartlamp.domain.model

/** Один запис історії (Л.Р. №5) — доменна модель, без анотацій Room. */
data class SensorRecord(
    val id: Long = 0,
    val timestamp: Long,
    val sensorValue: Float,          // нахил, °
    val actionTriggered: Boolean,    // чи був активний актуатор (тривога)
    val sensorType: String = TYPE_TILT,
    val activity: String? = null,    // стан від ML (Л.Р. №6)
    val systemState: SystemState = SystemState.NORMAL,
    val synced: Boolean = false,     // чи відправлено в хмару (Л.Р. №3, №7)
) {
    companion object {
        const val TYPE_TILT = "tilt_deg"
    }
}
