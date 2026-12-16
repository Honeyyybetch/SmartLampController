package com.lpnu.smartlamp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import com.lpnu.smartlamp.data.remote.dto.ControlDto
import com.lpnu.smartlamp.data.remote.sse.FirebaseStreamParser

/** Л.Р. №4: розбір подій Firebase (Server-Sent Events) з вузла /control. */
class FirebaseStreamParserTest {

    private fun FirebaseStreamParser.state(event: String, data: String): ControlDto {
        val result = onEvent(event, data)
        assertTrue("очікувався Update, а прийшло $result", result is FirebaseStreamParser.Result.Update)
        return (result as FirebaseStreamParser.Result.Update).state
    }

    @Test
    fun emptyNodeGivesDefaults() {
        val s = FirebaseStreamParser().state("put", """{"path":"/","data":null}""")
        assertEquals(ControlDto(), s)
    }

    @Test
    fun fullPutAndSingleFieldChange() {
        val parser = FirebaseStreamParser()
        val first = parser.state("put", """{"path":"/","data":{"led_status":true,"led_color":"#FF5722","siren":false}}""")
        assertTrue(first.ledStatus)
        assertEquals("#FF5722", first.ledColor)

        // у консолі змінили лише led_status
        val second = parser.state("put", """{"path":"/led_status","data":false}""")
        assertFalse(second.ledStatus)
        assertEquals("#FF5722", second.ledColor)
    }

    @Test
    fun patchMergesFields() {
        val parser = FirebaseStreamParser()
        parser.state("put", """{"path":"/","data":{"led_status":false,"led_color":"#FFC107","siren":false}}""")
        val s = parser.state("patch", """{"path":"/","data":{"siren":true,"led_color":"#2196F3"}}""")
        assertTrue(s.siren)
        assertEquals("#2196F3", s.ledColor)
        assertFalse(s.ledStatus)
    }

    @Test
    fun keepAliveAndCancel() {
        val parser = FirebaseStreamParser()
        assertEquals(FirebaseStreamParser.Result.KeepAlive, parser.onEvent("keep-alive", "null"))
        assertTrue(parser.onEvent("cancel", "null") is FirebaseStreamParser.Result.Cancelled)
    }
}
