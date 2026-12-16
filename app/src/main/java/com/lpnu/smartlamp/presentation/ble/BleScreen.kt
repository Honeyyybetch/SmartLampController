package com.lpnu.smartlamp.presentation.ble

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lpnu.smartlamp.domain.model.ble.BleProfile
import com.lpnu.smartlamp.presentation.ble.components.BleConnectionCard
import com.lpnu.smartlamp.presentation.ble.components.BleControlCard
import com.lpnu.smartlamp.presentation.ble.components.BleScanCard
import com.lpnu.smartlamp.presentation.ble.components.BleTerminalCard
import com.lpnu.smartlamp.presentation.common.components.ScreenColumn
import com.lpnu.smartlamp.presentation.common.components.ScreenHeader
import com.lpnu.smartlamp.presentation.common.mvi.UiEffect
import com.lpnu.smartlamp.presentation.preview.PreviewStates
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import org.koin.androidx.compose.koinViewModel

private val BLE_PERMISSIONS = arrayOf(
    Manifest.permission.BLUETOOTH_SCAN,
    Manifest.permission.BLUETOOTH_CONNECT,
    Manifest.permission.ACCESS_FINE_LOCATION,
)

@Composable
fun BleRoute(onMessage: (String) -> Unit, viewModel: BleViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel, onMessage)
    BleScreen(state, viewModel::onIntent)
}

@Composable
private fun CollectEffects(viewModel: BleViewModel, onMessage: (String) -> Unit) {
    androidx.compose.runtime.LaunchedEffect(viewModel) {
        viewModel.effects.collect { if (it is UiEffect.ShowMessage) onMessage(it.text) }
    }
}

/** Л.Р. №2. Екран BLE-хаба: сканування, з'єднання, команди реле, термінал обміну. */
@Composable
fun BleScreen(state: BleUiState, onIntent: (BleIntent) -> Unit) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        onIntent(BleIntent.PermissionsResult(result.values.all { it }))
        onIntent(BleIntent.StartScan)
    }
    val onScanClick: () -> Unit = {
        val granted = BLE_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (granted) {
            onIntent(BleIntent.PermissionsResult(true))
            onIntent(BleIntent.StartScan)
        } else {
            permissionLauncher.launch(BLE_PERMISSIONS)
        }
    }
    ScreenColumn {
        ScreenHeader("BLE-хаб · Smart Relay", "Bluetooth Interface Layer (Mock): ${BleProfile.DEVICE_NAME}")
        BleConnectionCard(state, onIntent)
        BleScanCard(state, onScanClick, onIntent)
        BleControlCard(state, state.lamp, onIntent)
        BleTerminalCard(state.log, onIntent)
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun BleScreenPreview() = SmartLampTheme { BleScreen(PreviewStates.ble) {} }
