package com.lpnu.smartlamp.domain.model

/** Показники акселерометра (м/с²). */
data class AccelReading(val x: Float, val y: Float, val z: Float)

/** «Сирий» знімок обох сенсорів. null — сенсор ще не надіслав даних або відсутній. */
data class SensorSnapshot(
    val accel: AccelReading?,
    val distanceCm: Float?,
)
