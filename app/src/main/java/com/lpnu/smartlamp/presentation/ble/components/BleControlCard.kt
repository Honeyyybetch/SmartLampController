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
internal fun BleControlCard(state: BleUiState, lamp: com.lpnu.smartlamp.domain.model.LampReading, onIntent: (BleIntent) -> Unit) {
    val linkUp = state.connection.isLinkUp
    var text by rememberSaveable { mutableStateOf("") }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Керування пристроєм (COMMAND)", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onIntent(BleIntent.SendCommand(BleProfile.CMD_RELAY_ON)) },
                    enabled = linkUp,
                    modifier = Modifier.weight(1f),
                ) { Text("Реле ON") }
                OutlinedButton(
                    onClick = { onIntent(BleIntent.SendCommand(BleProfile.CMD_RELAY_OFF)) },
                    enabled = linkUp,
                    modifier = Modifier.weight(1f),
                ) { Text("Реле OFF") }
                OutlinedButton(
                    onClick = { onIntent(BleIntent.ReadStatus) },
                    enabled = linkUp,
                    modifier = Modifier.weight(1f),
                ) { Text("Статус") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(25, 60, 100).forEach { percent ->
                    OutlinedButton(
                        onClick = { onIntent(BleIntent.SendCommand(BleProfile.cmdLevel(percent))) },
                        enabled = linkUp,
                        modifier = Modifier.weight(1f),
                    ) { Text("$percent%") }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Довільні дані") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        onIntent(BleIntent.SendCommand(text))
                        text = ""
                    },
                    enabled = linkUp && text.isNotBlank(),
                ) { Text("Надіслати") }
            }
            HorizontalDivider()
            SettingRow(
                title = "Авто-відправка стану лампи (TELEMETRY)",
                subtitle = "Зараз: ${lamp.level.title}, ${lamp.level.brightness}%",
                checked = state.autoSync,
                onToggle = { onIntent(BleIntent.ToggleAutoSync) },
            )
            SettingRow(
                title = "Імітувати перешкоди",
                subtitle = "Втрата пакетів, тайм-аути, обриви зв'язку",
                checked = state.interference,
                onToggle = { onIntent(BleIntent.ToggleInterference) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BleControlCardPreview() = SmartLampTheme {
    BleControlCard(com.lpnu.smartlamp.presentation.preview.PreviewStates.ble, com.lpnu.smartlamp.presentation.preview.PreviewData.reading, onIntent = {})
}
