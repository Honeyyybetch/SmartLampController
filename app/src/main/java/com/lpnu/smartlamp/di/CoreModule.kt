package com.lpnu.smartlamp.di

import com.google.gson.Gson
import com.lpnu.smartlamp.BuildConfig
import com.lpnu.smartlamp.core.Clock
import com.lpnu.smartlamp.core.DefaultDispatcherProvider
import com.lpnu.smartlamp.core.DispatcherProvider
import com.lpnu.smartlamp.core.Logger
import com.lpnu.smartlamp.core.SystemClock
import com.lpnu.smartlamp.data.logging.AndroidLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Спільні залежності: логер (лише debug), диспетчери, годинник, Gson, scope застосунку. */
val coreModule = module {
    single<Logger> { AndroidLogger(enabled = BuildConfig.LOGS_ENABLED) }
    single<DispatcherProvider> { DefaultDispatcherProvider }
    single<Clock> { SystemClock }
    single { Gson() }
    single(named(APP_SCOPE)) { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
}

const val APP_SCOPE = "appScope"
