package com.lpnu.smartlamp.domain.logic.ml

/**
 * Л.Р. №6. Кільцевий буфер (Circular Buffer) для вікна акселерометра.
 *
 * Зберігає останні [capacity] вимірів (x, y, z). Коли буфер повний, новий вимір
 * записується на місце найстарішого — пам'ять не росте, копіювання масиву не потрібне.
 */
class CircularBuffer(val capacity: Int = WINDOW_SIZE) {

    private val data = FloatArray(capacity * AXES)
    private var head = 0          // куди писати наступний вимір
    var size = 0                  // скільки вимірів уже є
        private set

    val isFull: Boolean get() = size == capacity

    fun add(x: Float, y: Float, z: Float) {
        val i = head * AXES
        data[i] = x
        data[i + 1] = y
        data[i + 2] = z
        head = (head + 1) % capacity
        if (size < capacity) size++
    }

    /** Вікно у хронологічному порядку (від найстарішого до найновішого): [x0, y0, z0, x1, y1, z1, ...]. */
    fun snapshot(): FloatArray {
        val out = FloatArray(size * AXES)
        val start = if (isFull) head else 0
        for (k in 0 until size) {
            val src = ((start + k) % capacity) * AXES
            out[k * AXES] = data[src]
            out[k * AXES + 1] = data[src + 1]
            out[k * AXES + 2] = data[src + 2]
        }
        return out
    }

    fun clear() {
        head = 0
        size = 0
    }

    companion object {
        const val AXES = 3
        /** 20 вимірів при 20 Гц = вікно 1 секунда. */
        const val WINDOW_SIZE = 20
    }
}
