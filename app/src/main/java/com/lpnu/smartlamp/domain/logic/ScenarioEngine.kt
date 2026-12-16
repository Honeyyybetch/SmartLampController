package com.lpnu.smartlamp.domain.logic

import com.lpnu.smartlamp.domain.model.LampReading
import com.lpnu.smartlamp.domain.model.ScenarioMetric
import com.lpnu.smartlamp.domain.model.SmartScenario

/**
 * Л.Р. №7. Виконання Smart-сценаріїв користувача.
 * Сценарій спрацьовує на «передньому фронті» (умова стала true) і не частіше ніж раз на cooldownSec.
 */
class ScenarioEngine {
    private val lastFired = mutableMapOf<Long, Long>()
    private val wasTrue = mutableMapOf<Long, Boolean>()

    fun valueOf(metric: ScenarioMetric, reading: LampReading): Float? = when (metric) {
        ScenarioMetric.TILT -> if (reading.hasAccelData) reading.tiltDeg else null
        ScenarioMetric.ACCELERATION -> if (reading.hasAccelData) reading.magnitude else null
        ScenarioMetric.DISTANCE -> reading.distanceCm
    }

    /** Повертає сценарії, які треба виконати зараз. */
    fun evaluate(scenarios: List<SmartScenario>, reading: LampReading, now: Long): List<SmartScenario> {
        val fired = mutableListOf<SmartScenario>()
        for (s in scenarios) {
            if (!s.enabled) continue
            val value = valueOf(s.metric, reading) ?: continue
            val condition = s.comparison.test(value, s.threshold)
            val before = wasTrue[s.id] ?: false
            wasTrue[s.id] = condition
            if (!condition || before) continue
            val last = lastFired[s.id]
            if (last != null && now - last < s.cooldownSec * 1000L) continue
            lastFired[s.id] = now
            fired += s
        }
        return fired
    }

    fun reset() {
        lastFired.clear()
        wasTrue.clear()
    }
}
