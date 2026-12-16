package com.lpnu.smartlamp.presentation.cloud

import com.lpnu.smartlamp.domain.model.CloudLinkState
import com.lpnu.smartlamp.domain.model.LogEntry
import com.lpnu.smartlamp.domain.model.SyncStatus

/** Л.Р. №3 + №7. State екрана «Хмара». */
data class CloudUiState(
    val configured: Boolean = false,
    val baseUrl: String = "",
    val online: Boolean = true,
    val status: SyncStatus = SyncStatus.IDLE,
    val link: CloudLinkState = CloudLinkState.NOT_CONFIGURED,
    val sentCount: Int = 0,
    val pendingCount: Int = 0,
    val failedCount: Int = 0,
    val lastSuccessAt: Long? = null,
    val lastPayloadJson: String = "",
    val log: List<LogEntry> = emptyList(),
)

sealed interface CloudIntent {
    data object SyncNow : CloudIntent
    data object Reconnect : CloudIntent
    data object ClearLog : CloudIntent
}
