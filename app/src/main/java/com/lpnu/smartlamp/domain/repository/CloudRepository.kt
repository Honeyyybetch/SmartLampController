package com.lpnu.smartlamp.domain.repository

import com.lpnu.smartlamp.domain.model.CloudCommand
import com.lpnu.smartlamp.domain.model.DeviceReport
import com.lpnu.smartlamp.domain.model.SensorRecord
import kotlinx.coroutines.flow.Flow

/** Л.Р. №3–4. Хмара (Firebase Realtime Database через REST). */
interface CloudRepository {
    val isConfigured: Boolean
    val baseUrl: String
    val deviceId: String

    /** Відправка запису історії. Повертає ключ запису в Firebase. */
    suspend fun upload(record: SensorRecord): Result<String>
    suspend fun getControl(): Result<CloudCommand?>
    suspend fun putControl(command: CloudCommand): Result<CloudCommand>
    suspend fun reportStatus(report: DeviceReport): Result<Unit>

    /** Події з вузла /control (Server-Sent Events). */
    fun controlStream(): Flow<CloudCommand>

    /** JSON, який піде в хмару (для показу на екрані). */
    fun preview(record: SensorRecord): String
}
