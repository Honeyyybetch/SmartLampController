package com.lpnu.smartlamp.domain.model

/** Рівні (стани) розумної лампи. brightness — яскравість у відсотках. */
enum class LampLevel(val title: String, val brightness: Int) {
    OFF("Вимкнена", 0),
    DIM("Нічник", 25),
    MEDIUM("Середня", 60),
    BRIGHT("Максимальна", 100),
    SAFETY_OFF("Аварійне вимкнення", 0),
}
