package com.lpnu.smartlamp.domain.model

/** Можливості й стан виконавчих пристроїв смартфона (Л.Р. №4). */
data class ActuatorStatus(
    val torchOn: Boolean = false,
    val torchVirtual: Boolean = true,
    val hasVibrator: Boolean = false,
)
