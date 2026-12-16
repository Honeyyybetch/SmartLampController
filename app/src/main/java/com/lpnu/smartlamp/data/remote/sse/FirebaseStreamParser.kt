package com.lpnu.smartlamp.data.remote.sse

import com.google.gson.Gson
import com.lpnu.smartlamp.data.remote.dto.ControlDto
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/**
 * Л.Р. №4. Розбирає потік подій Firebase REST API (Server-Sent Events).
 *
 * Firebase надсилає рядки виду:
 *   event: put
 *   data: {"path":"/","data":{"led_status":true,"led_color":"#FF5722","siren":false}}
 *
 *   event: put
 *   data: {"path":"/led_status","data":false}      <- змінено одне поле в консолі
 *
 *   event: keep-alive
 *   data: null
 *
 * Парсер тримає поточну копію вузла /control і після кожної події віддає новий [ControlDto].
 * Це той самий принцип, що й ValueEventListener у Firebase SDK, тільки через HTTP.
 */
class FirebaseStreamParser(private val gson: Gson = Gson()) {

    sealed interface Result {
        data class Update(val state: ControlDto) : Result
        data object KeepAlive : Result
        data class Cancelled(val reason: String) : Result
        data object Ignored : Result
    }

    private var current: JsonObject = JsonObject()

    fun onEvent(event: String?, data: String): Result = when (event) {
        "put" -> applyPut(data)
        "patch" -> applyPatch(data)
        "keep-alive" -> Result.KeepAlive
        "cancel", "auth_revoked" -> Result.Cancelled("$event: $data")
        else -> Result.Ignored
    }

    private fun applyPut(raw: String): Result {
        val message = parseMessage(raw) ?: return Result.Ignored
        val (segments, value) = message
        if (segments.isEmpty()) {
            current = if (value is JsonObject) value.deepCopy() else JsonObject()
        } else {
            setAt(segments, value)
        }
        return update()
    }

    private fun applyPatch(raw: String): Result {
        val message = parseMessage(raw) ?: return Result.Ignored
        val (segments, value) = message
        if (value !is JsonObject) return Result.Ignored
        for ((key, child) in value.entrySet()) {
            setAt(segments + key, child)
        }
        return update()
    }

    /** {"path": "/a/b", "data": ...} -> (["a","b"], data). */
    private fun parseMessage(raw: String): Pair<List<String>, JsonElement>? = try {
        val obj = JsonParser.parseString(raw).asJsonObject
        val path = obj.get("path")?.asString ?: "/"
        val segments = path.split('/').filter { it.isNotEmpty() }
        segments to (obj.get("data") ?: JsonNull.INSTANCE)
    } catch (e: Exception) {
        null
    }

    private fun setAt(segments: List<String>, value: JsonElement) {
        var node = current
        for (key in segments.dropLast(1)) {
            val child = node.get(key)
            node = if (child is JsonObject) child else JsonObject().also { node.add(key, it) }
        }
        val last = segments.last()
        if (value.isJsonNull) node.remove(last) else node.add(last, value.deepCopy())
    }

    private fun update(): Result =
        Result.Update(gson.fromJson(current, ControlDto::class.java) ?: ControlDto())
}
