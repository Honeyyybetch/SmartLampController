package com.lpnu.smartlamp.domain.repository

/**
 * Л.Р. №6. ML-модель (реалізація — TensorFlow Lite у data/ml).
 * На вхід — підготовлені ознаки [1, 77], на вихід — ймовірності 4 класів.
 */
interface ActivityClassifier {
    val inputShape: List<Int>
    val outputShape: List<Int>
    fun predict(features: FloatArray): FloatArray
    fun close()
}

/** Завантажує модель (може кинути виняток, якщо файлу немає або він пошкоджений). */
fun interface ActivityClassifierLoader {
    fun load(): ActivityClassifier
}
