package com.lpnu.smartlamp.data.remote

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.lpnu.smartlamp.core.AppError
import com.lpnu.smartlamp.core.AppException
import com.lpnu.smartlamp.core.Logger
import com.lpnu.smartlamp.data.error.ErrorMapper
import com.lpnu.smartlamp.data.remote.api.FirebaseApi
import com.lpnu.smartlamp.data.remote.mapper.CloudMapper.toDomain
import com.lpnu.smartlamp.data.remote.mapper.CloudMapper.toDto
import com.lpnu.smartlamp.data.remote.sse.FirebaseStreamParser
import com.lpnu.smartlamp.domain.model.CloudCommand
import com.lpnu.smartlamp.domain.model.DeviceReport
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.domain.repository.CloudRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import retrofit2.HttpException
import java.io.IOException

/**
 * Л.Р. №3–4. Мережева логіка: Retrofit + Gson для POST/GET/PUT/PATCH і OkHttp для потоку подій /control.
 * Клієнти OkHttp і Retrofit створюються в DI (di/DataModule.kt).
 */
class CloudRepositoryImpl(
    override val baseUrl: String,
    override val deviceId: String,
    private val api: FirebaseApi?,
    private val streamClient: OkHttpClient,
    private val gson: Gson,
    private val logger: Logger,
) : CloudRepository {

    override val isConfigured: Boolean get() = api != null && baseUrl.isNotEmpty()

    private val prettyGson: Gson = GsonBuilder().setPrettyPrinting().create()

    override suspend fun upload(record: SensorRecord): Result<String> =
        call("POST /sensorData") { it.pushSensorData(record.toDto(deviceId)).name ?: "?" }

    override suspend fun getControl(): Result<CloudCommand?> = call("GET /control") { api ->
        val response = api.getControl()
        if (!response.isSuccessful) throw HttpException(response)
        response.body()?.toDomain()
    }

    override suspend fun putControl(command: CloudCommand): Result<CloudCommand> =
        call("PUT /control") { it.putControl(command.toDto()).toDomain() }

    override suspend fun reportStatus(report: DeviceReport): Result<Unit> =
        call("PATCH /device_status") { it.patchDeviceStatus(report.toDto()); Unit }

    override fun preview(record: SensorRecord): String = prettyGson.toJson(record.toDto(deviceId))

    override fun controlStream(): Flow<CloudCommand> = callbackFlow {
        if (!isConfigured) throw AppException(AppError.CloudNotConfigured)
        val request = Request.Builder()
            .url(baseUrl + "control.json")
            .header("Accept", "text/event-stream")
            .build()
        val call = streamClient.newCall(request)
        logger.d(TAG, "SSE --> GET ${request.url}")

        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                close(ErrorMapper.map(e))
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { res ->
                    if (!res.isSuccessful) {
                        close(AppException(AppError.Technical("HTTP ${res.code}")))
                        return
                    }
                    val source = res.body?.source()
                    if (source == null) {
                        close(AppException(AppError.Technical("empty body")))
                        return
                    }
                    val parser = FirebaseStreamParser(gson)
                    var event: String? = null
                    try {
                        while (true) {
                            val line = source.readUtf8Line() ?: break
                            when {
                                line.startsWith("event:") -> event = line.substringAfter(':').trim()
                                line.startsWith("data:") -> {
                                    val data = line.substringAfter(':').trim()
                                    logger.d(TAG, "SSE <-- event=$event data=$data")
                                    when (val result = parser.onEvent(event, data)) {
                                        is FirebaseStreamParser.Result.Update -> trySend(result.state.toDomain())
                                        is FirebaseStreamParser.Result.Cancelled -> {
                                            close(AppException(AppError.Technical(result.reason)))
                                            return
                                        }
                                        else -> Unit
                                    }
                                }
                                line.isEmpty() -> event = null
                            }
                        }
                        close()
                    } catch (e: Exception) {
                        close(ErrorMapper.map(e))
                    }
                }
            }
        })
        awaitClose { call.cancel() }
    }

    private suspend fun <T> call(name: String, block: suspend (FirebaseApi) -> T): Result<T> {
        val api = api ?: return Result.failure(AppException(AppError.CloudNotConfigured))
        return try {
            Result.success(block(api))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.e(TAG, "$name failed", e)
            Result.failure(ErrorMapper.map(e))
        }
    }

    companion object {
        const val TAG = "SmartLampCloud"
    }
}
