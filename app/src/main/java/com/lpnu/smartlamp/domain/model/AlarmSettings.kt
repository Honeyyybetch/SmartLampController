package com.lpnu.smartlamp.domain.model

/**
 * Налаштування тривоги, які користувач може змінити (Л.Р. №7).
 *  alarmOnDeg / alarmOffDeg — пороги нахилу з гістерезисом;
 *  freeFallG — нижче цього |a| (м/с²) пристрій вважається таким, що падає;
 *  smoothingPercent — сила фільтра шуму (0 — без фільтра, 90 — максимальне згладжування);
 *  confirmMs — скільки мс умова тривоги має триматися, щоб не було хибних спрацювань.
 */
data class AlarmSettings(
    val alarmOnDeg: Float = 45f,
    val alarmOffDeg: Float = 40f,
    val freeFallG: Float = 3f,
    val smoothingPercent: Int = 60,
    val confirmMs: Long = 300L,
) {
    companion object {
        val ALARM_ON_RANGE = 10f..170f
        val FREE_FALL_RANGE = 0.5f..8f
        val SMOOTHING_RANGE = 0..90
        val CONFIRM_RANGE = 0L..3_000L
        const val MIN_HYSTERESIS_DEG = 2f
        const val MIN_ALARM_OFF_DEG = 5f
    }
}
