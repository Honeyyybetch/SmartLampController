package com.lpnu.smartlamp.domain.usecase

import com.lpnu.smartlamp.core.AppError
import com.lpnu.smartlamp.core.AppException
import com.lpnu.smartlamp.core.DispatcherProvider
import com.lpnu.smartlamp.core.Logger
import com.lpnu.smartlamp.domain.logic.ml.ActivityFeatures
import com.lpnu.smartlamp.domain.logic.ml.CircularBuffer
import com.lpnu.smartlamp.domain.model.ActivityPrediction
import com.lpnu.smartlamp.domain.repository.ActivityClassifier
import com.lpnu.smartlamp.domain.repository.ActivityClassifierLoader
import kotlinx.coroutines.withContext

/**
 * Edge AI (Л.Р. №6): кільцевий буфер 20 вимірів -> 77 ознак -> модель TFLite -> клас.
 * Завантаження моделі та inference виконуються на Dispatchers.Default.
 */
class ClassifyActivityUseCase(
    private val loader: ActivityClassifierLoader,
    private val dispatchers: DispatcherProvider,
    private val logger: Logger,
    private val elapsed: () -> Long = { System.nanoTime() / 1_000_000 },
) {
    private val buffer = CircularBuffer()
    private var classifier: ActivityClassifier? = null

    val windowFill: Int get() = buffer.size
    val isLoaded: Boolean get() = classifier != null
    val inputShape: List<Int> get() = classifier?.inputShape.orEmpty()
    val outputShape: List<Int> get() = classifier?.outputShape.orEmpty()

    suspend fun load(): Result<Unit> {
        if (classifier != null) return Result.success(Unit)
        return withContext(dispatchers.default) {
            runCatching { classifier = loader.load() }
                .onFailure { logger.e(TAG, "Не вдалося завантажити модель", it) }
                .recoverCatching { throw AppException(AppError.ModelUnavailable, it) }
        }
    }

    fun add(x: Float, y: Float, z: Float) = buffer.add(x, y, z)

    fun clear() = buffer.clear()

    /** null — вікно ще не заповнене або модель не завантажена. */
    suspend operator fun invoke(): ActivityPrediction? {
        val c = classifier ?: return null
        if (!buffer.isFull) return null
        val window = buffer.snapshot()
        return withContext(dispatchers.default) {
            val start = elapsed()
            val probabilities = c.predict(ActivityFeatures.toModelInput(window))
            ActivityPrediction.from(probabilities, elapsed() - start)
        }
    }

    fun close() {
        classifier?.close()
        classifier = null
    }

    companion object {
        const val TAG = "SmartLampAI"
    }
}
