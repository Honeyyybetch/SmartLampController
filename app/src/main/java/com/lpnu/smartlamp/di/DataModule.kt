package com.lpnu.smartlamp.di

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.room.Room
import com.lpnu.smartlamp.BuildConfig
import com.lpnu.smartlamp.core.Logger
import com.lpnu.smartlamp.data.actuator.SmartActuator
import com.lpnu.smartlamp.data.ble.BleRepositoryImpl
import com.lpnu.smartlamp.data.ble.IBleConnector
import com.lpnu.smartlamp.data.ble.IBleScanner
import com.lpnu.smartlamp.data.ble.MockBleConnector
import com.lpnu.smartlamp.data.ble.MockBleScanner
import com.lpnu.smartlamp.data.local.HistoryRepositoryImpl
import com.lpnu.smartlamp.data.local.db.AppDatabase
import com.lpnu.smartlamp.data.ml.TfLiteActivityClassifier
import com.lpnu.smartlamp.data.network.NetworkRepositoryImpl
import com.lpnu.smartlamp.data.remote.CloudConfig
import com.lpnu.smartlamp.data.remote.CloudRepositoryImpl
import com.lpnu.smartlamp.data.remote.api.FirebaseApi
import com.lpnu.smartlamp.data.sensor.SensorDataSource
import com.lpnu.smartlamp.data.sensor.SensorRepositoryImpl
import com.lpnu.smartlamp.data.settings.SettingsRepositoryImpl
import com.lpnu.smartlamp.domain.repository.ActivityClassifierLoader
import com.lpnu.smartlamp.domain.repository.ActuatorRepository
import com.lpnu.smartlamp.domain.repository.BleRepository
import com.lpnu.smartlamp.domain.repository.CloudRepository
import com.lpnu.smartlamp.domain.repository.HistoryRepository
import com.lpnu.smartlamp.domain.repository.NetworkRepository
import com.lpnu.smartlamp.domain.repository.SensorRepository
import com.lpnu.smartlamp.domain.repository.SettingsRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Data-шар: реалізації репозиторіїв (усі — single, по одному екземпляру на застосунок). */
val dataModule = module {
    // ---------------------------------------------------------------- Л.Р. №1: сенсори
    single { SensorDataSource(androidContext().applicationContext, get()) }
    single<SensorRepository> { SensorRepositoryImpl(get()) }

    // ---------------------------------------------------------------- Л.Р. №2: BLE (Mock)
    single<IBleScanner> { MockBleScanner() }
    single<IBleConnector> {
        val logger = get<Logger>()
        MockBleConnector(get(named(APP_SCOPE)), logcat = { logger.d("SmartLampBLE", it) })
    }
    single<BleRepository> { BleRepositoryImpl(get(), get()) }

    // ---------------------------------------------------------------- Л.Р. №3–4: мережа і хмара
    single(named(HTTP_CLIENT)) {
        val logger = get<Logger>()
        OkHttpClient.Builder()
            .apply {
                // HTTP-логи (тіла JSON) — лише в debug-збірці
                if (BuildConfig.LOGS_ENABLED) {
                    addInterceptor(
                        HttpLoggingInterceptor { logger.d("SmartLampCloud", it) }
                            .apply { level = HttpLoggingInterceptor.Level.BODY },
                    )
                }
            }
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }
    single(named(STREAM_CLIENT)) {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)   // потік подій тримається відкритим
            .build()
    }
    single<CloudRepository> {
        val baseUrl = CloudConfig.normalizeBaseUrl(BuildConfig.FIREBASE_DB_URL)
        val api = baseUrl?.let { url ->
            Retrofit.Builder()
                .baseUrl(url)
                .client(get(named(HTTP_CLIENT)))
                .addConverterFactory(GsonConverterFactory.create(get()))
                .build()
                .create(FirebaseApi::class.java)
        }
        CloudRepositoryImpl(
            baseUrl = baseUrl.orEmpty(),
            deviceId = deviceId(androidContext()),
            api = api,
            streamClient = get(named(STREAM_CLIENT)),
            gson = get(),
            logger = get(),
        )
    }
    single<NetworkRepository> { NetworkRepositoryImpl(androidContext()) }

    // ---------------------------------------------------------------- Л.Р. №4: актуатори
    single<ActuatorRepository> { SmartActuator(androidContext(), get()) }

    // ---------------------------------------------------------------- Л.Р. №5: Room
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, AppDatabase.DB_NAME)
            .fallbackToDestructiveMigration()   // версія 1 -> 2: стара історія очищується
            .build()
    }
    single { get<AppDatabase>().sensorRecordDao() }
    single<HistoryRepository> {
        val context = androidContext()
        HistoryRepositoryImpl(get(), get(), get()) { context.filesDir.usableSpace }
    }

    // ---------------------------------------------------------------- Л.Р. №6: TFLite
    single {
        val context = androidContext()
        ActivityClassifierLoader { TfLiteActivityClassifier(context) }
    }

    // ---------------------------------------------------------------- Л.Р. №7: налаштування
    single<SettingsRepository> {
        SettingsRepositoryImpl(
            prefs = androidContext().getSharedPreferences(SettingsRepositoryImpl.PREFS_NAME, Context.MODE_PRIVATE),
            gson = get(),
            dispatchers = get(),
            logger = get(),
        )
    }
}

private const val HTTP_CLIENT = "http"
private const val STREAM_CLIENT = "stream"

@SuppressLint("HardwareIds")
private fun deviceId(context: Context): String {
    val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    return "lamp-" + (androidId ?: "unknown").take(8)
}
