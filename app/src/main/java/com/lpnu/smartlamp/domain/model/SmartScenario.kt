package com.lpnu.smartlamp.domain.model

/** Що вимірюємо у сценарії. range — допустимий діапазон порогу. */
enum class ScenarioMetric(val title: String, val unit: String, val range: ClosedFloatingPointRange<Float>) {
    TILT("Нахил", "°", 0f..180f),
    ACCELERATION("Прискорення |a|", "м/с²", 0f..40f),
    DISTANCE("Відстань", "см", 0f..100f),
}

enum class Comparison(val symbol: String) {
    GREATER(">"),
    LESS("<");

    fun test(value: Float, threshold: Float): Boolean = when (this) {
        GREATER -> value > threshold
        LESS -> value < threshold
    }
}

/** Дія, яку виконує сценарій. */
enum class ScenarioAction(val title: String) {
    VIBRATE("Вібрація"),
    SIREN("Сирена"),
    TORCH_ON("Ліхтарик"),
    RELAY_OFF("Вимкнути реле (BLE)"),
    NOTIFY("Повідомлення"),
}

/**
 * Smart-сценарій користувача: «ЯКЩО metric comparison threshold ТО action».
 * Наприклад: «Якщо прискорення |a| > 10 м/с², тоді ввімкнути вібрацію».
 * cooldownSec — пауза, щоб сценарій не спрацьовував безперервно.
 */
data class SmartScenario(
    val id: Long,
    val name: String,
    val metric: ScenarioMetric,
    val comparison: Comparison,
    val threshold: Float,
    val action: ScenarioAction,
    val cooldownSec: Int = 10,
    val enabled: Boolean = true,
) {
    val description: String
        get() = "Якщо ${metric.title} ${comparison.symbol} ${formatNumber(threshold)} ${metric.unit} → ${action.title}"

    companion object {
        const val MAX_SCENARIOS = 10
        const val MAX_NAME_LENGTH = 30
        val COOLDOWN_RANGE = 1..600

        fun formatNumber(value: Float): String =
            if (value == value.toLong().toFloat()) value.toLong().toString() else "%.1f".format(value)

        /** Приклад з методички: «Якщо рівень X > 10, тоді ввімкнути вібрацію». */
        val DEFAULTS = listOf(
            SmartScenario(1, "Струс лампи", ScenarioMetric.ACCELERATION, Comparison.GREATER, 15f, ScenarioAction.VIBRATE),
            SmartScenario(2, "Сильний нахил", ScenarioMetric.TILT, Comparison.GREATER, 70f, ScenarioAction.RELAY_OFF, enabled = false),
        )
    }
}
