package com.lpnu.smartlamp.core

/**
 * Логер, яким користуються всі шари. Реалізація (data/logging/AndroidLogger)
 * пише в Logcat лише в debug-збірці. Помилки логуються з повним stacktrace.
 */
interface Logger {
    fun d(tag: String, message: String)
    fun e(tag: String, message: String, error: Throwable? = null)
}

/** Логер-заглушка: для юніт-тестів і @Preview. */
object NoOpLogger : Logger {
    override fun d(tag: String, message: String) = Unit
    override fun e(tag: String, message: String, error: Throwable?) = Unit
}
