package com.lpnu.smartlamp

import android.app.Application
import com.lpnu.smartlamp.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level
import org.koin.core.context.startKoin

/** Точка входу застосунку: запуск DI-контейнера Koin. */
class SmartLampApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(if (BuildConfig.LOGS_ENABLED) Level.ERROR else Level.NONE)
            androidContext(this@SmartLampApp)
            modules(appModules)
        }
    }
}
