package com.lpnu.smartlamp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.lpnu.smartlamp.data.local.entity.SensorRecordEntity
import kotlinx.coroutines.flow.Flow

/** Л.Р. №5. DAO таблиці sensor_records (реалізацію генерує Room через KSP). */
@Dao
interface SensorRecordDao {

    @Insert
    suspend fun insert(record: SensorRecordEntity): Long

    /** Останні [limit] записів у порядку часу — для графіка й Dashboard. */
    @Query("SELECT * FROM (SELECT * FROM sensor_records ORDER BY timestamp DESC LIMIT :limit) ORDER BY timestamp ASC")
    fun observeLast(limit: Int): Flow<List<SensorRecordEntity>>

    @Query("SELECT COUNT(*) FROM sensor_records")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM sensor_records WHERE synced = 0")
    fun observeUnsyncedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM sensor_records WHERE action_triggered = 1 AND timestamp >= :sinceMs")
    fun observeAlarmCount(sinceMs: Long): Flow<Int>

    @Query("SELECT * FROM sensor_records WHERE action_triggered = 1 ORDER BY timestamp DESC LIMIT :limit")
    fun observeAlarms(limit: Int): Flow<List<SensorRecordEntity>>

    /** Записи, які ще не в хмарі (найстаріші першими). */
    @Query("SELECT * FROM sensor_records WHERE synced = 0 ORDER BY timestamp ASC LIMIT :limit")
    suspend fun unsynced(limit: Int): List<SensorRecordEntity>

    @Query("UPDATE sensor_records SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Long>)

    @Query("SELECT COUNT(*) FROM sensor_records")
    suspend fun count(): Int

    /** Видалити [count] найстаріших записів (коли закінчується місце). */
    @Query("DELETE FROM sensor_records WHERE id IN (SELECT id FROM sensor_records ORDER BY timestamp ASC LIMIT :count)")
    suspend fun deleteOldest(count: Int): Int

    @Query("DELETE FROM sensor_records WHERE timestamp < :beforeMs")
    suspend fun deleteOlderThan(beforeMs: Long): Int

    @Query("DELETE FROM sensor_records")
    suspend fun clear()
}
