package com.lpnu.smartlamp.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lpnu.smartlamp.data.local.dao.SensorRecordDao
import com.lpnu.smartlamp.data.local.entity.SensorRecordEntity

/**
 * База даних Room (файл smart_lamp.db). Єдиний екземпляр створює Koin (single) у di/DataModule.kt.
 * Версія 2 (Л.Р. №7): додано стовпці system_state і synced.
 */
@Database(entities = [SensorRecordEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sensorRecordDao(): SensorRecordDao

    companion object {
        const val DB_NAME = "smart_lamp.db"
    }
}
