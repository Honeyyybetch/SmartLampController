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

/** Індикатор нахилу (Canvas): зелена зона ±45°, лінія — поточне положення "лампи". */
@Composable
internal fun TiltGauge(tiltDeg: Float, x: Float, modifier: Modifier = Modifier) {
    val tipped = LampLogic.isTipped(tiltDeg)
    val signed = if (x > 0f) -tiltDeg else tiltDeg
    val animated by animateFloatAsState(signed, label = "tilt")
    val lineColor = if (tipped) AlarmRed else SafeGreen
    val gridColor = MaterialTheme.colorScheme.onSurfaceVariant

    Canvas(
        modifier
            .fillMaxWidth()
            .height(150.dp)
            .clipToBounds()
    ) {
        val pivot = Offset(size.width / 2f, size.height - 8.dp.toPx())
        val len = minOf(size.height - 16.dp.toPx(), size.width / 2f - 8.dp.toPx())
        val arcTopLeft = Offset(pivot.x - len, pivot.y - len)
        val arcSize = Size(len * 2f, len * 2f)

        // Дозволена зона ±45° від вертикалі
        drawArc(
            color = SafeGreen.copy(alpha = 0.18f),
            startAngle = -90f - LampLogic.TILT_LIMIT_DEG,
            sweepAngle = 2f * LampLogic.TILT_LIMIT_DEG,
            useCenter = true,
            topLeft = arcTopLeft,
            size = arcSize,
        )
        // Шкала-півколо та вертикаль
        drawArc(
            color = gridColor.copy(alpha = 0.4f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = 2.dp.toPx()),
        )
        drawLine(gridColor.copy(alpha = 0.4f), pivot, Offset(pivot.x, pivot.y - len), strokeWidth = 1.dp.toPx())

        // Поточне положення
        val rad = Math.toRadians(animated.toDouble())
        val end = Offset(
            pivot.x + (len * sin(rad)).toFloat(),
            pivot.y - (len * cos(rad)).toFloat(),
        )
        drawLine(lineColor, pivot, end, strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(lineColor, radius = 9.dp.toPx(), center = end)
    }
}

@Preview(showBackground = true)
@Composable
private fun TiltGaugePreview() = SmartLampTheme {
    TiltGauge(30f, 4f, androidx.compose.ui.Modifier.size(200.dp, 120.dp))
}
