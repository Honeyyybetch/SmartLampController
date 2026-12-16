package com.lpnu.smartlamp.domain.model

/** Команди з хмари (вузол /control у Firebase, Л.Р. №4). */
data class CloudCommand(
    val ledStatus: Boolean = false,
    val ledColor: String? = DEFAULT_COLOR,
    val siren: Boolean = false,
) {
    companion object {
        const val DEFAULT_COLOR = "#FFC107"
    }
}

/** Звіт пристрою в хмару (/device_status). */
data class DeviceReport(
    val torchOn: Boolean,
    val alarm: Boolean,
    val systemState: SystemState,
    val activity: String?,
    val lampColor: String?,
    val lastCommand: String,
    val updatedAt: Long,
)

enum class CloudLinkState(val title: String) {
    NOT_CONFIGURED("Хмару не налаштовано"),
    CONNECTING("Підключення…"),
    LIVE("На зв'язку"),
    ERROR("Немає зв'язку, повтор…"),
}

enum class SyncStatus(val title: String) {
    NOT_CONFIGURED("Хмару не налаштовано"),
    IDLE("Очікування даних"),
    OK("Синхронізовано"),
    PENDING("Pending — дані чекають у БД"),
    ERROR("Помилка запиту"),
}

data class SyncInfo(
    val status: SyncStatus = SyncStatus.IDLE,
    val online: Boolean = true,
    val configured: Boolean = false,
    val baseUrl: String = "",
    val sentCount: Int = 0,
    val failedCount: Int = 0,
    val lastSuccessAt: Long? = null,
    val lastPayload: String = "",
)
