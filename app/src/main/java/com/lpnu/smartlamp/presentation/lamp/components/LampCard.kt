package com.lpnu.smartlamp.presentation.lamp.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.domain.model.LampLevel
import com.lpnu.smartlamp.domain.logic.LampLogic
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.LampAmber
import com.lpnu.smartlamp.presentation.theme.LampWarm
import com.lpnu.smartlamp.presentation.theme.SafeGreen
import kotlin.math.cos
import kotlin.math.sin
import com.lpnu.smartlamp.presentation.lamp.LampUiState
import com.lpnu.smartlamp.presentation.lamp.LampIntent
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

@Composable
internal fun LampCard(state: LampUiState, onIntent: (LampIntent) -> Unit) {
    val alarm = state.level == LampLevel.SAFETY_OFF
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LampIndicator(state.level, Modifier.size(170.dp))
            Text(
                state.level.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (alarm) AlarmRed else MaterialTheme.colorScheme.onSurface,
            )
            Text("Яскравість: ${state.level.brightness}%")
            LinearProgressIndicator(
                progress = { state.level.brightness / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = if (alarm) AlarmRed else LampAmber,
            )
            if (state.isLocked) {
                Text(
                    "Зафіксовано на ${state.lockedLevel?.brightness}% — рука не впливає",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedButton(onClick = { onIntent(LampIntent.ToggleLock) }) {
                    Text("Розблокувати")
                }
            } else {
                Button(onClick = { onIntent(LampIntent.ToggleLock) }) {
                    Text("Зафіксувати яскравість")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LampCardPreview() = SmartLampTheme {
    LampCard(com.lpnu.smartlamp.presentation.preview.PreviewStates.lamp, onIntent = {})
}
