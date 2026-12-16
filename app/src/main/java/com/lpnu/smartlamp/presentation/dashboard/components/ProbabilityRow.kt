package com.lpnu.smartlamp.presentation.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.domain.model.ActivityState
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.InfoBlue
import com.lpnu.smartlamp.presentation.theme.LampAmber
import com.lpnu.smartlamp.presentation.theme.SafeGreen
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Смужка ймовірності одного класу ML-моделі. */
@Composable
internal fun ProbabilityRow(state: ActivityState, probability: Float) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(state.title, modifier = Modifier.width(80.dp), style = MaterialTheme.typography.bodySmall)
        Box(
            Modifier
                .weight(1f)
                .height(10.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(5.dp)),
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(probability.coerceIn(0f, 1f))
                    .background(activityColor(state), RoundedCornerShape(5.dp)),
            )
        }
        Text("${(probability * 100).toInt()}%", modifier = Modifier.width(44.dp).padding(start = 6.dp), style = MaterialTheme.typography.bodySmall)
    }
}

internal fun activityColor(state: ActivityState): Color = when (state) {
    ActivityState.REST -> SafeGreen
    ActivityState.WALKING -> InfoBlue
    ActivityState.RUNNING -> LampAmber
    ActivityState.ANOMALY -> AlarmRed
}

@Preview(showBackground = true)
@Composable
private fun ProbabilityRowPreview() = SmartLampTheme { ProbabilityRow(ActivityState.WALKING, 0.92f) }
