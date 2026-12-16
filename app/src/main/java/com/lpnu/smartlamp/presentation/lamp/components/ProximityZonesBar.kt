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

/** Шкала зон яскравості з маркером поточної відстані. */
@Composable
internal fun ProximityZonesBar(ratio: Float?, modifier: Modifier = Modifier) {
    val markerColor = MaterialTheme.colorScheme.onSurface
    val animated by animateFloatAsState((ratio ?: 1f).coerceIn(0f, 1f), label = "ratio")
    val zones = listOf(
        Triple(0f, LampLogic.NEAR_RATIO, LampAmber),
        Triple(LampLogic.NEAR_RATIO, LampLogic.MID_RATIO, LampAmber.copy(alpha = 0.6f)),
        Triple(LampLogic.MID_RATIO, 1f, LampAmber.copy(alpha = 0.3f)),
    )
    Canvas(
        modifier
            .fillMaxWidth()
            .height(28.dp)
    ) {
        val h = 12.dp.toPx()
        val top = (size.height - h) / 2f
        zones.forEach { (start, end, color) ->
            drawRect(
                color = color,
                topLeft = Offset(size.width * start, top),
                size = Size(size.width * (end - start), h),
            )
        }
        val mx = (size.width * animated).coerceIn(3.dp.toPx(), size.width - 3.dp.toPx())
        drawLine(markerColor, Offset(mx, 0f), Offset(mx, size.height), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Preview(showBackground = true)
@Composable
private fun ProximityZonesBarPreview() = SmartLampTheme {
    ProximityZonesBar(0.4f, androidx.compose.ui.Modifier.fillMaxWidth())
}
