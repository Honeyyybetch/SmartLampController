package com.lpnu.smartlamp.presentation.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lpnu.smartlamp.domain.logic.ml.CircularBuffer
import com.lpnu.smartlamp.domain.model.ActivityState
import com.lpnu.smartlamp.domain.model.DemoSignal
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.dashboard.DashboardIntent
import com.lpnu.smartlamp.presentation.dashboard.DashboardUiState
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.AiPurple
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Віджет поточного стану з ML-моделі (Л.Р. №6) — «AI Insights». */
@Composable
internal fun AiInsightsCard(state: DashboardUiState, onIntent: (DashboardIntent) -> Unit) {
    SectionCard("AI Insights · TensorFlow Lite") {
        val p = state.prediction
        when {
            state.modelError -> Text("Модель недоступна — працює лише порогова логіка", color = MaterialTheme.colorScheme.error)
            !state.modelLoaded -> Text("Завантаження моделі…")
            p == null -> Text("Накопичення вікна: ${state.windowFill} / ${CircularBuffer.WINDOW_SIZE} вимірів")
            else -> {
                Text(
                    "Current Activity: ${p.state.english} (${(p.confidence * 100).toInt()}%)",
                    style = MaterialTheme.typography.titleLarge,
                    color = activityColor(p.state),
                )
                Text("${p.state.title} · inference ${p.inferenceMs} мс", style = MaterialTheme.typography.bodySmall)
                ActivityState.entries.forEachIndexed { i, s -> ProbabilityRow(s, p.probabilities.getOrElse(i) { 0f }) }
            }
        }
        if (state.modelLoaded) {
            Text(
                "Тензори: вхід ${state.inputShape}, вихід ${state.outputShape} · аномалій: ${state.anomalyCount}",
                style = MaterialTheme.typography.bodySmall,
                color = AiPurple,
            )
        }
        Text("Джерело даних", style = MaterialTheme.typography.labelLarge)
        DemoSignal.entries.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { demo ->
                    val click = { onIntent(DashboardIntent.SetDemo(demo)) }
                    if (state.demo == demo) {
                        Button(onClick = click, modifier = Modifier.weight(1f)) { Text(demo.title, fontSize = 12.sp) }
                    } else {
                        OutlinedButton(onClick = click, modifier = Modifier.weight(1f)) { Text(demo.title, fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiInsightsCardPreview() = SmartLampTheme { AiInsightsCard(PreviewStates.dashboard) {} }
