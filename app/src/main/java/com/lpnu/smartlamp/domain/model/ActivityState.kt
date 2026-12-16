package com.lpnu.smartlamp.domain.model

/** Л.Р. №6. Класи ML-моделі (порядок = вихідний тензор [1, 4]). */
enum class ActivityState(val title: String, val english: String) {
    REST("Спокій", "Rest"),
    WALKING("Ходьба", "Walking"),
    RUNNING("Біг", "Running"),
    ANOMALY("Аномалія", "Anomaly");

    companion object {
        fun fromIndex(index: Int): ActivityState = entries.getOrElse(index) { REST }
    }
}

/** Результат класифікації одного вікна акселерометра. */
data class ActivityPrediction(
    val state: ActivityState,
    val confidence: Float,
    val probabilities: List<Float>,
    val inferenceMs: Long,
) {
    companion object {
        /** argmax: клас з найбільшою ймовірністю. */
        fun from(probabilities: FloatArray, inferenceMs: Long): ActivityPrediction {
            require(probabilities.isNotEmpty()) { "Порожній вихід моделі" }
            var best = 0
            for (i in probabilities.indices) if (probabilities[i] > probabilities[best]) best = i
            return ActivityPrediction(ActivityState.fromIndex(best), probabilities[best], probabilities.toList(), inferenceMs)
        }
    }
}
