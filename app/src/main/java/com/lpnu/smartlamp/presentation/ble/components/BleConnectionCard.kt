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
import com.lpnu.smartlamp.presentation.theme.InfoBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.lpnu.smartlamp.presentation.ble.BleUiState
import com.lpnu.smartlamp.presentation.ble.BleIntent
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

@Composable
internal fun BleConnectionCard(state: BleUiState, onIntent: (BleIntent) -> Unit) {
    val c = state.connection
    val (color, description) = when (c) {
        ConnectionState.Disconnected -> Color.Gray to "Немає з'єднання з пристроєм"
        is ConnectionState.Connecting -> LampAmber to "Встановлення з'єднання (connectGatt)…"
        is ConnectionState.DiscoveringServices -> LampAmber to "Пошук GATT-сервісів…"
        is ConnectionState.Connected -> SafeGreen to "Готово до обміну даними"
        is ConnectionState.Transferring -> InfoBlue to "Йде передача даних…"
        is ConnectionState.Reconnecting -> AlarmRed to "Зв'язок втрачено — автоперепідключення…"
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Статус з'єднання", fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(16.dp)
                        .background(color, CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    c.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = color,
                )
            }
            Text(description, style = MaterialTheme.typography.bodyMedium)
            c.deviceOrNull?.let { device ->
                Text(
                    "${device.name} · ${device.address}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            state.lastStatus?.let { st ->
                val relay = if (st["R"] == "1") "ON" else "OFF"
                Text(
                    "Пристрій: реле $relay · рівень ${st["L"] ?: "—"}% · батарея ${st["B"] ?: "—"}%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
            }
            if (c != ConnectionState.Disconnected) {
                OutlinedButton(onClick = { onIntent(BleIntent.Disconnect) }) {
                    Text("Відключити")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BleConnectionCardPreview() = SmartLampTheme {
    BleConnectionCard(com.lpnu.smartlamp.presentation.preview.PreviewStates.ble, onIntent = {})
}
