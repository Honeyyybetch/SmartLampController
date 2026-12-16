package com.lpnu.smartlamp.presentation.cloud

import androidx.lifecycle.viewModelScope
import com.lpnu.smartlamp.domain.model.LogSource
import com.lpnu.smartlamp.domain.repository.HistoryRepository
import com.lpnu.smartlamp.domain.system.SmartSystem
import com.lpnu.smartlamp.presentation.common.mvi.MviViewModel
import com.lpnu.smartlamp.presentation.common.mvi.UiEffect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Л.Р. №3. Хмарна синхронізація: Pending-записи лежать у Room і відправляються в Firebase. */
class CloudViewModel(
    private val system: SmartSystem,
    history: HistoryRepository,
) : MviViewModel<CloudUiState, CloudIntent, UiEffect>(CloudUiState()) {

    init {
        viewModelScope.launch {
            combine(system.state, history.unsyncedCount()) { s, pending -> s to pending }.collect { (s, pending) ->
                setState {
                    copy(
                        configured = s.sync.configured,
                        baseUrl = s.sync.baseUrl,
                        online = s.sync.online,
                        status = s.sync.status,
                        link = s.cloudLink,
                        sentCount = s.sync.sentCount,
                        pendingCount = pending,
                        failedCount = s.sync.failedCount,
                        lastSuccessAt = s.sync.lastSuccessAt,
                        lastPayloadJson = s.sync.lastPayload,
                        log = s.log.filter { it.source == LogSource.SYNC || it.source == LogSource.CLOUD },
                    )
                }
            }
        }
    }

    override fun onIntent(intent: CloudIntent) {
        when (intent) {
            CloudIntent.SyncNow -> {
                if (!currentState.configured) sendEffect(UiEffect.ShowMessage("Хмару не налаштовано: додайте FIREBASE_DB_URL"))
                system.syncNow()
            }
            CloudIntent.Reconnect -> system.reconnectCloud()
            CloudIntent.ClearLog -> system.clearLog()
        }
    }
}
