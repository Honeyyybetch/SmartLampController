package com.lpnu.smartlamp.data.local

import android.database.sqlite.SQLiteFullException
import com.lpnu.smartlamp.core.AppError
import com.lpnu.smartlamp.core.AppException
import com.lpnu.smartlamp.core.DispatcherProvider
import com.lpnu.smartlamp.core.Logger
import com.lpnu.smartlamp.data.error.ErrorMapper
import com.lpnu.smartlamp.data.local.dao.SensorRecordDao
import com.lpnu.smartlamp.data.local.mapper.RecordMapper.toDomain
import com.lpnu.smartlamp.data.local.mapper.RecordMapper.toEntity
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.domain.repository.HistoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Л.Р. №5 + №7. Room-репозиторій. Усі запити — на Dispatchers.IO.
 *
 * Захист від переповнення пам'яті:
 *  - не більше MAX_ROWS записів (найстаріші видаляються);
 *  - якщо вільного місця на диску < MIN_FREE_BYTES — видаляється половина історії;
 *  - SQLiteFullException -> видаляємо половину історії і пробуємо ще раз; не вийшло — AppError.StorageFull.
 */
class HistoryRepositoryImpl(
    private val dao: SensorRecordDao,
    private val dispatchers: DispatcherProvider,
    private val logger: Logger,
    private val freeBytes: () -> Long,
) : HistoryRepository {

    private var insertsSinceCheck = 0

    override fun lastRecords(limit: Int): Flow<List<SensorRecord>> = dao.observeLast(limit).map { list -> list.map { it.toDomain() } }
    override fun totalCount(): Flow<Int> = dao.observeCount()
    override fun unsyncedCount(): Flow<Int> = dao.observeUnsyncedCount()
    override fun alarmCountSince(sinceMs: Long): Flow<Int> = dao.observeAlarmCount(sinceMs)
    override fun lastAlarms(limit: Int): Flow<List<SensorRecord>> = dao.observeAlarms(limit).map { list -> list.map { it.toDomain() } }

    override suspend fun save(record: SensorRecord): Long = withContext(dispatchers.io) {
        guarded("insert") {
            if (++insertsSinceCheck >= CHECK_EVERY) {
                insertsSinceCheck = 0
                enforceLimits()
            }
            try {
                dao.insert(record.toEntity())
            } catch (e: SQLiteFullException) {
                logger.e(TAG, "SQLITE_FULL — видаляю половину історії", e)
                dao.deleteOldest(dao.count() / 2)
                try {
                    dao.insert(record.toEntity())
                } catch (again: SQLiteFullException) {
                    throw AppException(AppError.StorageFull, again)
                }
            }
        }
    }

    override suspend fun unsynced(limit: Int): List<SensorRecord> = withContext(dispatchers.io) {
        guarded("unsynced") { dao.unsynced(limit).map { it.toDomain() } }
    }

    override suspend fun markSynced(ids: List<Long>) = withContext(dispatchers.io) {
        guarded("markSynced") { dao.markSynced(ids) }
    }

    override suspend fun deleteOlderThan(beforeMs: Long): Int = withContext(dispatchers.io) {
        guarded("deleteOlderThan") { dao.deleteOlderThan(beforeMs) }
    }

    override suspend fun clear() = withContext(dispatchers.io) { guarded("clear") { dao.clear() } }

    private suspend fun enforceLimits() {
        val count = dao.count()
        if (count > MAX_ROWS) {
            val removed = dao.deleteOldest(count - MAX_ROWS)
            logger.d(TAG, "Ліміт $MAX_ROWS записів: видалено $removed найстаріших")
        }
        if (freeBytes() < MIN_FREE_BYTES) {
            val removed = dao.deleteOldest(dao.count() / 2)
            logger.e(TAG, "Мало вільного місця (${freeBytes() / 1024} КБ): видалено $removed записів")
            throw AppException(AppError.StorageFull)
        }
    }

    private suspend fun <T> guarded(name: String, block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: AppException) {
        throw e
    } catch (e: Exception) {
        logger.e(TAG, "Room: $name", e)
        throw ErrorMapper.map(e)
    }

    companion object {
        const val TAG = "SmartLampRoom"
        const val MAX_ROWS = 20_000
        const val MIN_FREE_BYTES = 10L * 1024 * 1024
        const val CHECK_EVERY = 200
    }
}
