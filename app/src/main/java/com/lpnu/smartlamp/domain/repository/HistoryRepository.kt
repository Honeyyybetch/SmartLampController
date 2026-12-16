package com.lpnu.smartlamp.domain.repository

import com.lpnu.smartlamp.domain.model.SensorRecord
import kotlinx.coroutines.flow.Flow

/** Л.Р. №5. Локальна історія (Room). Помилки запису приходять як AppException. */
interface HistoryRepository {
    fun lastRecords(limit: Int): Flow<List<SensorRecord>>
    fun totalCount(): Flow<Int>
    fun unsyncedCount(): Flow<Int>
    fun alarmCountSince(sinceMs: Long): Flow<Int>
    fun lastAlarms(limit: Int): Flow<List<SensorRecord>>

    suspend fun save(record: SensorRecord): Long
    suspend fun unsynced(limit: Int): List<SensorRecord>
    suspend fun markSynced(ids: List<Long>)
    suspend fun deleteOlderThan(beforeMs: Long): Int
    suspend fun clear()
}
