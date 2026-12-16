package com.lpnu.smartlamp.domain.logic

import com.lpnu.smartlamp.domain.model.AlarmSettings

/**
 * Л.Р. №4. Блок прийняття рішень з гістерезисом. Пороги беруться з налаштувань користувача (Л.Р. №7).
 *   IF нахил > alarmOnDeg  OR  |a| < freeFallG  THEN тривога
 *   тривога знімається, коли нахил < alarmOffDeg.
 */
object DecisionEngine {

    data class Input(val tiltDeg: Float, val magnitude: Float)

    data class Decision(
        val alarm: Boolean,        // чи активна тривога
        val startAlarm: Boolean,   // тривога щойно почалась
        val reason: String,
    )

    fun evaluate(input: Input, wasAlarm: Boolean, settings: AlarmSettings = AlarmSettings()): Decision {
        val freeFall = input.magnitude > 0.01f && input.magnitude < settings.freeFallG
        val tipped = if (wasAlarm) input.tiltDeg > settings.alarmOffDeg else input.tiltDeg > settings.alarmOnDeg
        val alarm = tipped || freeFall
        val reason = when {
            freeFall -> "Вільне падіння: |a| = %.1f м/с² < %.1f".format(input.magnitude, settings.freeFallG)
            tipped && !wasAlarm -> "Нахил %.0f° > %.0f° → ТРИВОГА".format(input.tiltDeg, settings.alarmOnDeg)
            tipped -> "Нахил %.0f° — тривога триває (знімається при < %.0f°)".format(input.tiltDeg, settings.alarmOffDeg)
            wasAlarm -> "Нахил %.0f° < %.0f° → тривогу знято".format(input.tiltDeg, settings.alarmOffDeg)
            else -> "Норма"
        }
        return Decision(alarm = alarm, startAlarm = alarm && !wasAlarm, reason = reason)
    }
}
