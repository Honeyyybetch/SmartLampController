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

/** Графічний індикатор (Canvas): світіння лампи залежить від яскравості. */
@Composable
internal fun LampIndicator(level: LampLevel, modifier: Modifier = Modifier) {
    val glow by animateFloatAsState(
        targetValue = level.brightness / 100f,
        animationSpec = tween(400),
        label = "glow",
    )
    val alarm = level == LampLevel.SAFETY_OFF
    val baseColor = MaterialTheme.colorScheme.onSurfaceVariant

    Canvas(modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height * 0.42f)

        // Ореол світла: прозорість пропорційна яскравості
        if (glow > 0.01f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LampWarm.copy(alpha = 0.9f * glow), Color.Transparent),
                    center = c,
                    radius = r,
                ),
                radius = r,
                center = c,
            )
        }
        // Колба
        val bulbColor = if (alarm) AlarmRed else lerp(Color(0xFF6D6A64), LampAmber, glow)
        drawCircle(color = bulbColor, radius = r * 0.32f, center = c)
        // Цоколь
        val baseW = r * 0.34f
        val baseH = r * 0.22f
        drawRoundRect(
            color = baseColor,
            topLeft = Offset(c.x - baseW / 2f, c.y + r * 0.30f),
            size = Size(baseW, baseH),
            cornerRadius = CornerRadius(6.dp.toPx()),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LampIndicatorPreview() = SmartLampTheme {
    LampIndicator(com.lpnu.smartlamp.domain.model.LampLevel.BRIGHT, androidx.compose.ui.Modifier.size(160.dp))
}
