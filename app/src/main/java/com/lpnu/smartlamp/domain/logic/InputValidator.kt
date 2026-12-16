package com.lpnu.smartlamp.domain.logic

import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.ScenarioMetric
import com.lpnu.smartlamp.domain.model.SmartScenario

/** Результат перевірки одного поля вводу. */
sealed interface FieldResult<out T> {
    data class Valid<T>(val value: T) : FieldResult<T>
    data class Invalid(val message: String) : FieldResult<Nothing>
}

/**
 * Л.Р. №7. Перевірка того, що ввів користувач (edge-cases):
 * порожнє поле, букви, кома замість крапки, NaN/Infinity, від'ємні та завеликі числа,
 * занадто довгий ввід. Жоден ввід не може «покласти» додаток чи зламати логіку.
 */
object InputValidator {
    const val MAX_INPUT_LENGTH = 8

    fun parseNumber(raw: String, range: ClosedFloatingPointRange<Float>, unit: String = ""): FieldResult<Float> {
        val text = raw.trim().replace(',', '.')
        if (text.isEmpty()) return FieldResult.Invalid("Введіть число")
        if (text.length > MAX_INPUT_LENGTH) return FieldResult.Invalid("Занадто довге значення")
        val value = text.toFloatOrNull() ?: return FieldResult.Invalid("Дозволені лише цифри")
        if (value.isNaN() || value.isInfinite()) return FieldResult.Invalid("Некоректне число")
        if (value !in range) {
            return FieldResult.Invalid("Від ${fmt(range.start)} до ${fmt(range.endInclusive)} $unit".trim())
        }
        return FieldResult.Valid(value)
    }

    fun parseInt(raw: String, range: IntRange, unit: String = ""): FieldResult<Int> {
        val text = raw.trim()
        if (text.isEmpty()) return FieldResult.Invalid("Введіть число")
        if (text.length > MAX_INPUT_LENGTH) return FieldResult.Invalid("Занадто довге значення")
        val value = text.toIntOrNull() ?: return FieldResult.Invalid("Лише ціле число")
        if (value !in range) return FieldResult.Invalid("Від ${range.first} до ${range.last} $unit".trim())
        return FieldResult.Valid(value)
    }

    private fun fmt(v: Float): String = SmartScenario.formatNumber(v)
}

/** Тексти з полів форми налаштувань тривоги. */
data class AlarmSettingsInput(
    val alarmOn: String,
    val alarmOff: String,
    val freeFall: String,
    val smoothing: String,
    val confirmMs: String,
)

/** Результат перевірки форми: або готові налаштування, або помилки по полях. */
data class ValidationResult<T>(val value: T?, val errors: Map<String, String>) {
    val isValid: Boolean get() = value != null && errors.isEmpty()
}

object AlarmSettingsValidator {
    const val FIELD_ON = "alarmOn"
    const val FIELD_OFF = "alarmOff"
    const val FIELD_FREE_FALL = "freeFall"
    const val FIELD_SMOOTHING = "smoothing"
    const val FIELD_CONFIRM = "confirm"

    fun validate(input: AlarmSettingsInput): ValidationResult<AlarmSettings> {
        val errors = linkedMapOf<String, String>()
        val on = InputValidator.parseNumber(input.alarmOn, AlarmSettings.ALARM_ON_RANGE, "°")
        val off = InputValidator.parseNumber(input.alarmOff, AlarmSettings.MIN_ALARM_OFF_DEG..AlarmSettings.ALARM_ON_RANGE.endInclusive, "°")
        val fall = InputValidator.parseNumber(input.freeFall, AlarmSettings.FREE_FALL_RANGE, "м/с²")
        val smooth = InputValidator.parseInt(input.smoothing, AlarmSettings.SMOOTHING_RANGE, "%")
        val confirm = InputValidator.parseInt(
            input.confirmMs,
            AlarmSettings.CONFIRM_RANGE.first.toInt()..AlarmSettings.CONFIRM_RANGE.last.toInt(),
            "мс",
        )
        if (on is FieldResult.Invalid) errors[FIELD_ON] = on.message
        if (off is FieldResult.Invalid) errors[FIELD_OFF] = off.message
        if (fall is FieldResult.Invalid) errors[FIELD_FREE_FALL] = fall.message
        if (smooth is FieldResult.Invalid) errors[FIELD_SMOOTHING] = smooth.message
        if (confirm is FieldResult.Invalid) errors[FIELD_CONFIRM] = confirm.message

        // Бізнес-правило: поріг вимкнення має бути нижчим за поріг увімкнення (гістерезис)
        if (on is FieldResult.Valid && off is FieldResult.Valid &&
            off.value > on.value - AlarmSettings.MIN_HYSTERESIS_DEG
        ) {
            errors[FIELD_OFF] = "Має бути менше за поріг тривоги щонайменше на ${AlarmSettings.MIN_HYSTERESIS_DEG.toInt()}°"
        }
        if (errors.isNotEmpty()) return ValidationResult(null, errors)
        return ValidationResult(
            AlarmSettings(
                alarmOnDeg = (on as FieldResult.Valid).value,
                alarmOffDeg = (off as FieldResult.Valid).value,
                freeFallG = (fall as FieldResult.Valid).value,
                smoothingPercent = (smooth as FieldResult.Valid).value,
                confirmMs = (confirm as FieldResult.Valid).value.toLong(),
            ),
            emptyMap(),
        )
    }
}

/** Тексти з форми нового сценарію. */
data class ScenarioInput(
    val name: String,
    val metric: ScenarioMetric,
    val comparison: com.lpnu.smartlamp.domain.model.Comparison,
    val threshold: String,
    val action: com.lpnu.smartlamp.domain.model.ScenarioAction,
    val cooldown: String,
)

object ScenarioValidator {
    const val FIELD_NAME = "name"
    const val FIELD_THRESHOLD = "threshold"
    const val FIELD_COOLDOWN = "cooldown"
    const val FIELD_LIMIT = "limit"

    fun validate(input: ScenarioInput, existing: List<SmartScenario>, newId: Long): ValidationResult<SmartScenario> {
        val errors = linkedMapOf<String, String>()
        val name = input.name.trim()
        when {
            name.isEmpty() -> errors[FIELD_NAME] = "Введіть назву"
            name.length > SmartScenario.MAX_NAME_LENGTH -> errors[FIELD_NAME] = "Не довше ${SmartScenario.MAX_NAME_LENGTH} символів"
            existing.any { it.name.equals(name, ignoreCase = true) } -> errors[FIELD_NAME] = "Сценарій з такою назвою вже є"
        }
        val threshold = InputValidator.parseNumber(input.threshold, input.metric.range, input.metric.unit)
        if (threshold is FieldResult.Invalid) errors[FIELD_THRESHOLD] = threshold.message
        val cooldown = InputValidator.parseInt(input.cooldown, SmartScenario.COOLDOWN_RANGE, "с")
        if (cooldown is FieldResult.Invalid) errors[FIELD_COOLDOWN] = cooldown.message
        if (existing.size >= SmartScenario.MAX_SCENARIOS) {
            errors[FIELD_LIMIT] = "Можна мати не більше ${SmartScenario.MAX_SCENARIOS} сценаріїв"
        }
        if (errors.isNotEmpty()) return ValidationResult(null, errors)
        return ValidationResult(
            SmartScenario(
                id = newId,
                name = name,
                metric = input.metric,
                comparison = input.comparison,
                threshold = (threshold as FieldResult.Valid).value,
                action = input.action,
                cooldownSec = (cooldown as FieldResult.Valid).value,
            ),
            emptyMap(),
        )
    }
}
