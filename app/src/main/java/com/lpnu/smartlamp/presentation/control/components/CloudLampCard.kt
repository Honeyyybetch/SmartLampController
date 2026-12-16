package com.lpnu.smartlamp.presentation.control.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.domain.model.CloudLinkState
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.common.components.StatusDot
import com.lpnu.smartlamp.presentation.control.ControlIntent
import com.lpnu.smartlamp.presentation.control.ControlUiState
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.LampAmber
import com.lpnu.smartlamp.presentation.theme.SafeGreen
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Віртуальна лампа: стан і колір задаються з консолі Firebase (Cloud-to-Device). */
@Composable
internal fun CloudLampCard(state: ControlUiState, onIntent: (ControlIntent) -> Unit) {
    val cloud = state.cloud
    val target = if (cloud?.ledStatus == true) parseColor(cloud.ledColor) else Color(0xFF5F5F5F)
    val lampColor by animateColorAsState(target, animationSpec = tween(400), label = "lamp")
    val linkColor = when (state.link) {
        CloudLinkState.LIVE -> SafeGreen
        CloudLinkState.ERROR -> AlarmRed
        CloudLinkState.CONNECTING -> LampAmber
        CloudLinkState.NOT_CONFIGURED -> Color.Gray
    }
    SectionCard("Віртуальна лампа (команда з хмари)") {
        Canvas(Modifier.size(120.dp).align(Alignment.CenterHorizontally)) {
            val r = size.minDimension / 2f
            if (cloud?.ledStatus == true) {
                drawCircle(Brush.radialGradient(listOf(lampColor.copy(alpha = 0.7f), Color.Transparent), center, r), r)
            }
            drawCircle(color = lampColor, radius = r * 0.42f)
        }
        Text(
            "led_status = ${cloud?.ledStatus ?: "—"} · led_color = ${cloud?.ledColor ?: "—"} · siren = ${cloud?.siren ?: "—"}",
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StatusDot(linkColor)
            Spacer(Modifier.width(8.dp))
            Text("Firebase: ${state.link.title}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            if (state.link == CloudLinkState.ERROR) {
                OutlinedButton(onClick = { onIntent(ControlIntent.Reconnect) }) { Text("Повтор") }
            }
        }
    }
}

/** "#FF5722" -> Color; некоректний рядок не ламає екран — стає бурштиновим. */
internal fun parseColor(hex: String?): Color = try {
    Color(android.graphics.Color.parseColor(hex ?: "#FFC107"))
} catch (e: IllegalArgumentException) {
    LampAmber
}

@Preview(showBackground = true)
@Composable
private fun CloudLampCardPreview() = SmartLampTheme { CloudLampCard(PreviewStates.control) {} }
