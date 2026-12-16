package com.lpnu.smartlamp.domain.model

enum class LogSource { AUTO, CLOUD, MANUAL, AI, SCENARIO, SYNC, BLE, SYSTEM }

/** Рядок журналу рішень системи. ok: true — успіх, false — помилка, null — інформація. */
data class LogEntry(val timeMs: Long, val source: LogSource, val text: String, val ok: Boolean? = null)
