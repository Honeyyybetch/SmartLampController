package com.lpnu.smartlamp.data.logging

import android.util.Log
import com.lpnu.smartlamp.core.Logger

/**
 * Логер для Logcat. enabled = BuildConfig.LOGS_ENABLED:
 *  debug-збірка — усі логи (помилки з повним stacktrace), release-збірка — жодних логів.
 */
class AndroidLogger(private val enabled: Boolean) : Logger {
    override fun d(tag: String, message: String) {
        if (enabled) Log.d(tag, message)
    }

    override fun e(tag: String, message: String, error: Throwable?) {
        if (enabled) Log.e(tag, message, error)
    }
}
