package com.lpnu.smartlamp.presentation.root

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lpnu.smartlamp.presentation.analytics.AnalyticsRoute
import com.lpnu.smartlamp.presentation.ble.BleRoute
import com.lpnu.smartlamp.presentation.cloud.CloudRoute
import com.lpnu.smartlamp.presentation.common.mvi.UiEffect
import com.lpnu.smartlamp.presentation.control.ControlRoute
import com.lpnu.smartlamp.presentation.dashboard.DashboardRoute
import com.lpnu.smartlamp.presentation.lamp.LampRoute
import com.lpnu.smartlamp.presentation.root.components.AppTabRow
import com.lpnu.smartlamp.presentation.scenarios.ScenariosRoute
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

/**
 * Корінь інтерфейсу. ON_START -> SmartSystem.start() (сенсори увімкнено),
 * ON_STOP -> stop() (сенсори вимкнено, немає витоків і витрат батареї у фоні).
 */
@Composable
fun RootScreen(viewModel: RootViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { text ->
        snackbar.currentSnackbarData?.dismiss()
        scope.launch { snackbar.showSnackbar(text) }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onIntent(RootIntent.AppStarted) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onIntent(RootIntent.AppStopped) }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { if (it is UiEffect.ShowMessage) showMessage(it.text) }
    }

    Scaffold(
        topBar = { AppTabRow(state.selectedTab, state.systemState) { viewModel.onIntent(RootIntent.SelectTab(it)) } },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (state.selectedTab) {
                AppTab.DASHBOARD -> DashboardRoute()
                AppTab.LAMP -> LampRoute()
                AppTab.BLE -> BleRoute(onMessage = showMessage)
                AppTab.CLOUD -> CloudRoute()
                AppTab.CONTROL -> ControlRoute()
                AppTab.ANALYTICS -> AnalyticsRoute()
                AppTab.SCENARIOS -> ScenariosRoute(onMessage = showMessage)
            }
        }
    }
}
