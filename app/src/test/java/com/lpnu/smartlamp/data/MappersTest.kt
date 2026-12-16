package com.lpnu.smartlamp.data

import com.google.gson.Gson
import com.lpnu.smartlamp.data.remote.CloudConfig
import com.lpnu.smartlamp.data.remote.dto.ControlDto
import com.lpnu.smartlamp.data.remote.mapper.CloudMapper.toDomain
import com.lpnu.smartlamp.data.remote.mapper.CloudMapper.toDto
import com.lpnu.smartlamp.data.settings.AlarmSettingsDto
import com.lpnu.smartlamp.data.settings.ScenarioDto
import com.lpnu.smartlamp.data.settings.SettingsMapper.toDomain
import com.lpnu.smartlamp.data.settings.SettingsMapper.toDomainOrNull
import com.lpnu.smartlamp.data.settings.SettingsMapper.toDto
import com.lpnu.smartlamp.domain.model.AlarmSettings
import com.lpnu.smartlamp.domain.model.CloudCommand
import com.lpnu.smartlamp.domain.model.DeviceReport
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.domain.model.SmartScenario
import com.lpnu.smartlamp.domain.model.SystemState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MappersTest {
    @Test
    fun recordToJson() {
        val dto = SensorRecord(timestamp = 5, sensorValue = 30f, actionTriggered = true, activity = "Біг",
            systemState = SystemState.CRITICAL).toDto("lamp-1")
        val json = Gson().toJson(dto)
        assertTrue(json.contains("\"deviceId\":\"lamp-1\""))
        assertTrue(json.contains("\"systemState\":\"CRITICAL\""))
    }

    @Test
    fun controlRoundTrip() {
        val cmd = CloudCommand(ledStatus = true, ledColor = "#FF0000", siren = true)
        assertEquals(cmd, cmd.toDto().toDomain())
        val partial = Gson().fromJson("{\"led_status\":true}", ControlDto::class.java).toDomain()
        assertTrue(partial.ledStatus)
        val report = DeviceReport(true, false, SystemState.WARNING, null, null, "auto", 9).toDto()
        assertEquals("WARNING", report.systemState)
    }

    @Test
    fun baseUrl() {
        assertEquals("https://a.app/", CloudConfig.normalizeBaseUrl(" https://a.app "))
        assertEquals("https://a.app/", CloudConfig.normalizeBaseUrl("https://a.app/"))
        assertNull(CloudConfig.normalizeBaseUrl(""))
        assertNull(CloudConfig.normalizeBaseUrl("http://insecure"))
        assertNull(CloudConfig.normalizeBaseUrl(null))
    }

    @Test
    fun corruptedAlarmSettingsFallBackToDefaults() {
        assertEquals(AlarmSettings(), (null as AlarmSettingsDto?).toDomain())
        val broken = AlarmSettingsDto(alarmOnDeg = 999f, alarmOffDeg = -5f, freeFallG = 100f, smoothingPercent = 500, confirmMs = -1)
        val r = broken.toDomain()
        assertEquals(45f, r.alarmOnDeg, 0f)
        assertEquals(40f, r.alarmOffDeg, 0f)
        assertEquals(AlarmSettings().freeFallG, r.freeFallG, 0f)
        val custom = AlarmSettings(30f, 20f, 2f, 10, 100)
        assertEquals(custom, custom.toDto().toDomain())
        val badOff = AlarmSettingsDto(alarmOnDeg = 20f, alarmOffDeg = 19.5f).toDomain()
        assertEquals(15f, badOff.alarmOffDeg, 0f)     // гістерезис відновлено
    }

    @Test
    fun corruptedScenariosAreSkipped() {
        val ok = SmartScenario.DEFAULTS.first()
        assertEquals(ok, ok.toDto().toDomainOrNull())
        assertNull(ScenarioDto(id = 1, name = "x", metric = "UNKNOWN", comparison = "GREATER", threshold = 1f, action = "SIREN").toDomainOrNull())
        assertNull(ok.toDto().copy(threshold = 9999f).toDomainOrNull())
        assertNull(ok.toDto().copy(name = " ").toDomainOrNull())
        assertNull(ok.toDto().copy(id = null).toDomainOrNull())
        val fixed = ok.toDto().copy(cooldownSec = 0, enabled = null).toDomainOrNull()!!
        assertEquals(10, fixed.cooldownSec)
        assertTrue(fixed.enabled)
    }
}
