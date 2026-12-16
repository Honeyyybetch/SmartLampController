package com.lpnu.smartlamp.di

import com.lpnu.smartlamp.domain.system.SmartSystem
import com.lpnu.smartlamp.domain.usecase.ClassifyActivityUseCase
import com.lpnu.smartlamp.domain.usecase.ConnectRelayUseCase
import com.lpnu.smartlamp.domain.usecase.EvaluateSystemStateUseCase
import com.lpnu.smartlamp.domain.usecase.ExecuteActionUseCase
import com.lpnu.smartlamp.domain.usecase.ManageScenariosUseCase
import com.lpnu.smartlamp.domain.usecase.ProcessSensorReadingUseCase
import com.lpnu.smartlamp.domain.usecase.RecordReadingUseCase
import com.lpnu.smartlamp.domain.usecase.SaveAlarmSettingsUseCase
import com.lpnu.smartlamp.domain.usecase.SyncPendingRecordsUseCase
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Domain-шар: Use Cases і ядро SmartSystem (single — одне на весь застосунок). */
val domainModule = module {
    factory { ProcessSensorReadingUseCase() }
    factory { ClassifyActivityUseCase(get(), get(), get()) }
    factory { EvaluateSystemStateUseCase() }
    factory { RecordReadingUseCase(get()) }
    factory { SyncPendingRecordsUseCase(get(), get()) }
    factory { ExecuteActionUseCase(get(), get()) }
    factory { ConnectRelayUseCase(get()) }
    factory { SaveAlarmSettingsUseCase(get()) }
    factory { ManageScenariosUseCase(get()) }

    single {
        SmartSystem(
            sensors = get(),
            network = get(),
            cloud = get(),
            actuators = get(),
            history = get(),
            settings = get(),
            processReading = get(),
            classify = get(),
            evaluateState = get(),
            recordReading = get(),
            syncRecords = get(),
            executeAction = get(),
            connectRelayUseCase = get(),
            scope = get(named(APP_SCOPE)),
            clock = get(),
            logger = get(),
        )
    }
}
