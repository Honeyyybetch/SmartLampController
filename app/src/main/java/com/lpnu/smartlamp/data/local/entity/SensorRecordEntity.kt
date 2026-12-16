package com.lpnu.smartlamp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Л.Р. №5 + №7. Таблиця sensor_records.
 *  system_state — стан системи (NORMAL / WARNING / CRITICAL);
 *  synced       — чи відправлено запис у Firebase (дані без інтернету чекають тут).
 */
@Entity(
    tableName = "sensor_records",
    indices = [Index(value = ["timestamp"]), Index(value = ["synced"])],
)
data class SensorRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "timestamp") val timestamp: Long,
    @ColumnInfo(name = "sensor_value") val sensorValue: Float,
    @ColumnInfo(name = "action_triggered") val actionTriggered: Boolean,
    @ColumnInfo(name = "sensor_type") val sensorType: String,
    @ColumnInfo(name = "activity") val activity: String?,
    @ColumnInfo(name = "system_state") val systemState: String,
    @ColumnInfo(name = "synced") val synced: Boolean,
)
