package com.lpnu.smartlamp.presentation.ble.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.lpnu.smartlamp.domain.model.ble.BleDevice
import com.lpnu.smartlamp.domain.model.ble.BleLogEntry
import com.lpnu.smartlamp.domain.model.ble.BleProfile
import com.lpnu.smartlamp.domain.model.ble.ConnectionState
import com.lpnu.smartlamp.domain.model.ble.LogDirection
import com.lpnu.smartlamp.domain.model.ble.deviceOrNull
import com.lpnu.smartlamp.domain.model.ble.isLinkUp
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.LampAmber
import com.lpnu.smartlamp.presentation.theme.SafeGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.lpnu.smartlamp.presentation.ble.BleUiState
import com.lpnu.smartlamp.presentation.ble.BleIntent
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

@Composable
internal fun BleTerminalCard(log: List<BleLogEntry>, onIntent: (BleIntent) -> Unit) {
    val scroll = rememberScrollState()
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()) }

    // Автопрокрутка вниз, коли з'являються нові рядки
    LaunchedEffect(scroll) {
        snapshotFlow { scroll.maxValue }.collect { scroll.scrollTo(it) }
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Термінал обміну", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButton(onClick = { onIntent(BleIntent.ClearLog) }) { Text("Очистити") }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp, max = 360.dp)
                    .background(Color(0xFF15171A), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Column(Modifier.verticalScroll(scroll)) {
                    if (log.isEmpty()) {
                        Text("> очікування…", color = Color(0xFF9AA0A6), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    }
                    log.forEach { entry ->
                        val (mark, color) = when (entry.direction) {
                            LogDirection.TX -> "TX →" to LampAmber
                            LogDirection.RX -> "RX ←" to Color(0xFF7BD88F)
                            LogDirection.SYS -> "SYS " to Color(0xFF9AA0A6)
                            LogDirection.ERR -> "ERR ✕" to Color(0xFFFF6B6B)
                        }
                        Text(
                            "${timeFormat.format(Date(entry.timeMs))} $mark ${entry.text}",
                            color = color,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                        )
                        Spacer(Modifier.height(2.dp))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BleTerminalCardPreview() = SmartLampTheme {
    BleTerminalCard(com.lpnu.smartlamp.presentation.preview.PreviewStates.ble.log, onIntent = {})
}
