package com.lpnu.smartlamp.data.remote

/** Адреса бази з local.properties -> вигляд "https://.../" (Retrofit вимагає "/" в кінці). */
object CloudConfig {
    fun normalizeBaseUrl(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty() || !trimmed.startsWith("https://")) return null
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }
}
