package com.lpnu.smartlamp.di

import com.lpnu.smartlamp.presentation.analytics.AnalyticsViewModel
import com.lpnu.smartlamp.presentation.ble.BleViewModel
import com.lpnu.smartlamp.presentation.cloud.CloudViewModel
import com.lpnu.smartlamp.presentation.control.ControlViewModel
import com.lpnu.smartlamp.presentation.dashboard.DashboardViewModel
import com.lpnu.smartlamp.presentation.lamp.LampViewModel
import com.lpnu.smartlamp.presentation.root.RootViewModel
import com.lpnu.smartlamp.presentation.scenarios.ScenariosViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/** Presentation-шар: ViewModel кожного екрана (MVI). */
val presentationModule = module {
    viewModel { RootViewModel(get()) }
    viewModel { DashboardViewModel(get(), get(), get()) }
    viewModel { LampViewModel(get()) }
    viewModel { BleViewModel(get(), get(), get()) }
    viewModel { CloudViewModel(get(), get()) }
    viewModel { ControlViewModel(get(), get()) }
    viewModel { AnalyticsViewModel(get(), get(), get()) }
    viewModel { ScenariosViewModel(get(), get(), get(), get()) }
}

val appModules = listOf(coreModule, dataModule, domainModule, presentationModule)
