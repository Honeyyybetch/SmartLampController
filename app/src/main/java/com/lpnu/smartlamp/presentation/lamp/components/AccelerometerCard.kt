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
internal fun AccelerometerCard(state: LampUiState) {
    val tipped = LampLogic.isTipped(state.tiltDeg)
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Акселерометр (м/с²)", fontWeight = FontWeight.SemiBold)
            if (!state.hasAccelerometer) {
                Text("Сенсор відсутній на цьому пристрої", color = AlarmRed)
                return@Column
            }
            AxisRow("X", state.x, Color(0xFFEF5350))
            AxisRow("Y", state.y, Color(0xFF66BB6A))
            AxisRow("Z", state.z, Color(0xFF42A5F5))
            Text(
                "|a| = %.2f м/с²".format(state.magnitude),
                style = MaterialTheme.typography.bodySmall,
            )
            TiltGauge(tiltDeg = state.tiltDeg, x = state.x)
            Text(
                "Нахил від вертикалі: %.0f° (поріг %.0f°)".format(state.tiltDeg, LampLogic.TILT_LIMIT_DEG),
                color = if (tipped) AlarmRed else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AccelerometerCardPreview() = SmartLampTheme {
    AccelerometerCard(com.lpnu.smartlamp.presentation.preview.PreviewStates.lamp)
}
