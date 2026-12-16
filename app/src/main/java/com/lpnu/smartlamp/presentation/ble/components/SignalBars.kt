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

/** Індикатор сили сигналу (Canvas): 4 стовпчики, кількість активних залежить від RSSI. */
@Composable
internal fun SignalBars(rssi: Int) {
    val active = when {
        rssi > -60 -> 4
        rssi > -70 -> 3
        rssi > -80 -> 2
        else -> 1
    }
    val on = MaterialTheme.colorScheme.primary
    val off = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.size(width = 22.dp, height = 18.dp)) {
        val barW = size.width / 5f
        for (i in 0 until 4) {
            val h = size.height * (i + 1) / 4f
            drawRoundRect(
                color = if (i < active) on else off,
                topLeft = Offset(i * barW * 1.3f, size.height - h),
                size = Size(barW, h),
                cornerRadius = CornerRadius(2f),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SignalBarsPreview() = SmartLampTheme {
    SignalBars(-58)
}
