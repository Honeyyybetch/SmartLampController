package com.lpnu.smartlamp.domain.usecase

import com.lpnu.smartlamp.domain.model.ActivityPrediction
import com.lpnu.smartlamp.domain.model.ActivityState
import com.lpnu.smartlamp.domain.model.SystemState

/**
 * Бізнес-правило стану системи (Л.Р. №7):
 *  CRITICAL — тривога за порогами (нахил / вільне падіння) АБО ML впевнено бачить «Аномалію»;
 *  WARNING  — спрацював сценарій користувача або ML бачить «Біг» (лампу трясуть);
 *  NORMAL   — усе інше.
 */
class EvaluateSystemStateUseCase {
    operator fun invoke(alarm: Boolean, prediction: ActivityPrediction?, scenarioActive: Boolean): SystemState {
        val anomaly = prediction?.state == ActivityState.ANOMALY && prediction.confidence >= ANOMALY_CONFIDENCE
        return when {
            alarm || anomaly -> SystemState.CRITICAL
            scenarioActive || prediction?.state == ActivityState.RUNNING -> SystemState.WARNING
            else -> SystemState.NORMAL
        }
    }

    companion object {
        const val ANOMALY_CONFIDENCE = 0.8f
    }
}
