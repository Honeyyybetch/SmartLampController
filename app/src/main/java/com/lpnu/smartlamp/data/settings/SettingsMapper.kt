package com.lpnu.smartlamp.data.settings

import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.Comparison
import com.lpnu.smartlamp.domain.model.ScenarioAction
import com.lpnu.smartlamp.domain.model.ScenarioMetric
import com.lpnu.smartlamp.domain.model.SmartScenario

/**
 * DTO -> домен з перевіркою: пошкоджені або старі дані у сховищі не ламають логіку —
 * некоректне значення замінюється значенням за замовчуванням, некоректний сценарій пропускається.
 */
object SettingsMapper {

    fun AlarmSettingsDto?.toDomain(): AlarmSettings {
        val d = AlarmSettings()
        if (this == null) return d
        val on = alarmOnDeg?.takeIf { it in AlarmSettings.ALARM_ON_RANGE } ?: d.alarmOnDeg
        val off = alarmOffDeg?.takeIf { it >= AlarmSettings.MIN_ALARM_OFF_DEG && it <= on - AlarmSettings.MIN_HYSTERESIS_DEG }
            ?: (on - (d.alarmOnDeg - d.alarmOffDeg)).coerceAtLeast(AlarmSettings.MIN_ALARM_OFF_DEG)
        return AlarmSettings(
            alarmOnDeg = on,
            alarmOffDeg = off,
            freeFallG = freeFallG?.takeIf { it in AlarmSettings.FREE_FALL_RANGE } ?: d.freeFallG,
            smoothingPercent = smoothingPercent?.takeIf { it in AlarmSettings.SMOOTHING_RANGE } ?: d.smoothingPercent,
            confirmMs = confirmMs?.takeIf { it in AlarmSettings.CONFIRM_RANGE } ?: d.confirmMs,
        )
    }

    fun AlarmSettings.toDto() = AlarmSettingsDto(alarmOnDeg, alarmOffDeg, freeFallG, smoothingPercent, confirmMs)

    fun ScenarioDto.toDomainOrNull(): SmartScenario? {
        val metric = ScenarioMetric.entries.firstOrNull { it.name == metric } ?: return null
        val comparison = Comparison.entries.firstOrNull { it.name == comparison } ?: return null
        val action = ScenarioAction.entries.firstOrNull { it.name == action } ?: return null
        val name = name?.trim()?.takeIf { it.isNotEmpty() && it.length <= SmartScenario.MAX_NAME_LENGTH } ?: return null
        val threshold = threshold?.takeIf { it in metric.range } ?: return null
        return SmartScenario(
            id = id ?: return null,
            name = name,
            metric = metric,
            comparison = comparison,
            threshold = threshold,
            action = action,
            cooldownSec = cooldownSec?.takeIf { it in SmartScenario.COOLDOWN_RANGE } ?: 10,
            enabled = enabled ?: true,
        )
    }

    fun SmartScenario.toDto() = ScenarioDto(id, name, metric.name, comparison.name, threshold, action.name, cooldownSec, enabled)
}
