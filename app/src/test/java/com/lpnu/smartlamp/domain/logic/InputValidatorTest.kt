package com.lpnu.smartlamp.domain.logic

import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.Comparison
import com.lpnu.smartlamp.domain.model.ScenarioAction
import com.lpnu.smartlamp.domain.model.ScenarioMetric
import com.lpnu.smartlamp.domain.model.SmartScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Edge-cases: користувач не може ввести нічого, що зламає додаток. */
class InputValidatorTest {

    private fun invalid(r: FieldResult<*>) = r is FieldResult.Invalid

    @Test
    fun numbers() {
        val range = 0f..180f
        assertTrue(invalid(InputValidator.parseNumber("", range)))
        assertTrue(invalid(InputValidator.parseNumber("   ", range)))
        assertTrue(invalid(InputValidator.parseNumber("abc", range)))
        assertTrue(invalid(InputValidator.parseNumber("1e999", range)))
        assertTrue(invalid(InputValidator.parseNumber("NaN", range)))
        assertTrue(invalid(InputValidator.parseNumber("-5", range)))
        assertTrue(invalid(InputValidator.parseNumber("999", range)))
        assertTrue(invalid(InputValidator.parseNumber("123456789", range)))
        assertEquals(FieldResult.Valid(45.5f), InputValidator.parseNumber(" 45,5 ", range))
        assertEquals(FieldResult.Valid(0f), InputValidator.parseNumber("0", range))
        assertEquals("Від 0 до 180 °", (InputValidator.parseNumber("200", range, "°") as FieldResult.Invalid).message)
    }

    @Test
    fun integers() {
        assertTrue(invalid(InputValidator.parseInt("", 0..10)))
        assertTrue(invalid(InputValidator.parseInt("2.5", 0..10)))
        assertTrue(invalid(InputValidator.parseInt("11", 0..10)))
        assertTrue(invalid(InputValidator.parseInt("999999999999", 0..10)))
        assertEquals(FieldResult.Valid(7), InputValidator.parseInt(" 7 ", 0..10))
    }

    private fun alarmInput(on: String = "45", off: String = "40", fall: String = "3", sm: String = "60", c: String = "300") =
        AlarmSettingsInput(on, off, fall, sm, c)

    @Test
    fun validAlarmSettings() {
        val r = AlarmSettingsValidator.validate(alarmInput(on = "30", off = "25,5"))
        assertTrue(r.isValid)
        assertEquals(AlarmSettings(30f, 25.5f, 3f, 60, 300), r.value)
    }

    @Test
    fun hysteresisMustBeKept() {
        val r = AlarmSettingsValidator.validate(alarmInput(on = "45", off = "44"))
        assertFalse(r.isValid)
        assertTrue(r.errors.containsKey(AlarmSettingsValidator.FIELD_OFF))
        assertFalse(AlarmSettingsValidator.validate(alarmInput(on = "45", off = "60")).isValid)
    }

    @Test
    fun allFieldErrorsReported() {
        val r = AlarmSettingsValidator.validate(alarmInput(on = "", off = "x", fall = "100", sm = "95", c = "-1"))
        assertEquals(5, r.errors.size)
        assertEquals(null, r.value)
    }

    private fun scenario(name: String = "Струс", threshold: String = "10", cooldown: String = "10", metric: ScenarioMetric = ScenarioMetric.ACCELERATION) =
        ScenarioInput(name, metric, Comparison.GREATER, threshold, ScenarioAction.VIBRATE, cooldown)

    @Test
    fun validScenario() {
        val r = ScenarioValidator.validate(scenario(), emptyList(), 5)
        assertNotNull(r.value)
        assertEquals(5L, r.value!!.id)
        assertEquals(10f, r.value!!.threshold, 1e-6f)
    }

    @Test
    fun scenarioEdgeCases() {
        val existing = listOf(SmartScenario(1, "Струс", ScenarioMetric.TILT, Comparison.GREATER, 50f, ScenarioAction.SIREN))
        assertTrue(ScenarioValidator.validate(scenario(name = " "), emptyList(), 1).errors.containsKey(ScenarioValidator.FIELD_NAME))
        assertTrue(ScenarioValidator.validate(scenario(name = "x".repeat(31)), emptyList(), 1).errors.containsKey(ScenarioValidator.FIELD_NAME))
        assertTrue(ScenarioValidator.validate(scenario(name = "струс"), existing, 2).errors.containsKey(ScenarioValidator.FIELD_NAME))
        assertTrue(ScenarioValidator.validate(scenario(threshold = "500", metric = ScenarioMetric.TILT), emptyList(), 1)
            .errors.containsKey(ScenarioValidator.FIELD_THRESHOLD))
        assertTrue(ScenarioValidator.validate(scenario(cooldown = "0"), emptyList(), 1).errors.containsKey(ScenarioValidator.FIELD_COOLDOWN))
        val full = (1..SmartScenario.MAX_SCENARIOS).map { existing[0].copy(id = it.toLong(), name = "s$it") }
        assertTrue(ScenarioValidator.validate(scenario(name = "new"), full, 99).errors.containsKey(ScenarioValidator.FIELD_LIMIT))
    }
}
