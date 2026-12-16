package com.lpnu.smartlamp.presentation.root

import com.lpnu.smartlamp.domain.model.SystemState

/** Вкладки застосунку. lab — до якої лабораторної роботи відноситься екран. */
enum class AppTab(val title: String, val lab: String) {
    DASHBOARD("Головна", "Л.Р. №7"),
    LAMP("Лампа", "Л.Р. №1"),
    BLE("BLE", "Л.Р. №2"),
    CLOUD("Хмара", "Л.Р. №3"),
    CONTROL("Керування", "Л.Р. №4"),
    ANALYTICS("Аналітика", "Л.Р. №5"),
    SCENARIOS("Сценарії", "Л.Р. №7"),
}

data class RootUiState(
    val selectedTab: AppTab = AppTab.DASHBOARD,
    val systemState: SystemState = SystemState.NORMAL,
)

sealed interface RootIntent {
    data class SelectTab(val tab: AppTab) : RootIntent
    data object AppStarted : RootIntent
    data object AppStopped : RootIntent
}
