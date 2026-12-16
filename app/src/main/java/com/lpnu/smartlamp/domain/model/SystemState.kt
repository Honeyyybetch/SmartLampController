package com.lpnu.smartlamp.domain.model

/** Підсумковий стан смарт-системи (Л.Р. №7). */
enum class SystemState(val title: String) {
    NORMAL("Норма"),
    WARNING("Увага"),
    CRITICAL("Критичний"),
}
