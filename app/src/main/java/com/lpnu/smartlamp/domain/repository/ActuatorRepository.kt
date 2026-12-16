package com.lpnu.smartlamp.domain.repository

import kotlinx.coroutines.flow.StateFlow

/** Л.Р. №4. Виконавчі пристрої смартфона. */
interface ActuatorRepository {
    val torchOn: StateFlow<Boolean>
    val isTorchVirtual: Boolean
    val hasVibrator: Boolean

    /** true — справжній спалах, false — віртуальний ліхтарик (спалаху немає). */
    fun setTorch(on: Boolean): Boolean
    fun vibrate(): Boolean
    fun playSiren(): Boolean
    fun release()
}
