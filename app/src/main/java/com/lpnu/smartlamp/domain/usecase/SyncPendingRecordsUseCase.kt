package com.lpnu.smartlamp.domain.usecase

import com.lpnu.smartlamp.core.AppError
import com.lpnu.smartlamp.core.toAppError
import com.lpnu.smartlamp.domain.repository.CloudRepository
import com.lpnu.smartlamp.domain.repository.HistoryRepository

/**
 * Cloud Sync (Л.Р. №3 + №7): записи, які ще не в хмарі (synced = false), відправляються пачкою.
 * Без інтернету дані просто лишаються в БД і підуть, щойно мережа повернеться.
 */
class SyncPendingRecordsUseCase(
    private val history: HistoryRepository,
    private val cloud: CloudRepository,
) {
    data class Outcome(val sent: Int, val failed: Int, val lastKey: String?, val lastPayload: String?, val error: AppError?)

    suspend operator fun invoke(online: Boolean, batchSize: Int = BATCH_SIZE): Outcome {
        if (!cloud.isConfigured) return Outcome(0, 0, null, null, AppError.CloudNotConfigured)
        if (!online) return Outcome(0, 0, null, null, AppError.NoInternet)
        val pending = history.unsynced(batchSize)
        var sent = 0
        var lastKey: String? = null
        var lastPayload: String? = null
        val done = mutableListOf<Long>()
        for (record in pending) {
            val result = cloud.upload(record)
            val key = result.getOrNull()
            if (key == null) {
                if (done.isNotEmpty()) history.markSynced(done)
                val error = result.exceptionOrNull()?.toAppError() ?: AppError.Technical("upload")
                return Outcome(sent, 1, lastKey, lastPayload, error)
            }
            done += record.id
            sent++
            lastKey = key
            lastPayload = cloud.preview(record)
        }
        if (done.isNotEmpty()) history.markSynced(done)
        return Outcome(sent, 0, lastKey, lastPayload, null)
    }

    companion object {
        const val BATCH_SIZE = 20
    }
}
