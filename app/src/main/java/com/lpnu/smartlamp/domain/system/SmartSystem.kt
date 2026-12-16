package com.lpnu.smartlamp.domain.system

import com.lpnu.smartlamp.core.AppError
import com.lpnu.smartlamp.core.Clock
import com.lpnu.smartlamp.core.Logger
import com.lpnu.smartlamp.core.toAppError
import com.lpnu.smartlamp.domain.logic.ConfirmationGate
import com.lpnu.smartlamp.domain.logic.DecisionEngine
import com.lpnu.smartlamp.domain.logic.RecordPolicy
import com.lpnu.smartlamp.domain.logic.ScenarioEngine
import com.lpnu.smartlamp.domain.model.ActivityPrediction
import com.lpnu.smartlamp.domain.model.ActivityState
import com.lpnu.smartlamp.domain.model.CloudCommand
import com.lpnu.smartlamp.domain.model.CloudLinkState
import com.lpnu.smartlamp.domain.model.DemoSignal
import com.lpnu.smartlamp.domain.model.DeviceReport
import com.lpnu.smartlamp.domain.model.LampLevel
import com.lpnu.smartlamp.domain.model.LampReading
import com.lpnu.smartlamp.domain.model.LogEntry
import com.lpnu.smartlamp.domain.model.LogSource
import com.lpnu.smartlamp.domain.model.ScenarioAction
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.domain.model.SensorSnapshot
import com.lpnu.smartlamp.domain.model.SyncInfo
import com.lpnu.smartlamp.domain.model.SyncStatus
import com.lpnu.smartlamp.domain.model.SystemState
import com.lpnu.smartlamp.domain.repository.ActuatorRepository
import com.lpnu.smartlamp.domain.repository.CloudRepository
import com.lpnu.smartlamp.domain.repository.HistoryRepository
import com.lpnu.smartlamp.domain.repository.NetworkRepository
import com.lpnu.smartlamp.domain.repository.SensorRepository
import com.lpnu.smartlamp.domain.repository.SettingsRepository
import com.lpnu.smartlamp.domain.usecase.ClassifyActivityUseCase
import com.lpnu.smartlamp.domain.usecase.ConnectRelayUseCase
import com.lpnu.smartlamp.domain.usecase.EvaluateSystemStateUseCase
import com.lpnu.smartlamp.domain.usecase.ExecuteActionUseCase
import com.lpnu.smartlamp.domain.usecase.ProcessSensorReadingUseCase
import com.lpnu.smartlamp.domain.usecase.RecordReadingUseCase
import com.lpnu.smartlamp.domain.usecase.SyncPendingRecordsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.min

/** Стан усієї смарт-системи — з нього малюють усі екрани. */
data class SmartSystemState(
    val running: Boolean = false,
    val hasAccelerometer: Boolean = true,
    val hasProximity: Boolean = true,
    val reading: LampReading = LampReading(),
    // Edge AI (Л.Р. №6)
    val prediction: ActivityPrediction? = null,
    val modelLoaded: Boolean = false,
    val modelError: Boolean = false,
    val inputShape: String = "",
    val outputShape: String = "",
    val windowFill: Int = 0,
    val demo: DemoSignal = DemoSignal.OFF,
    val anomalyCount: Int = 0,
    // Рішення та актуатори (Л.Р. №4, №7)
    val autoMode: Boolean = true,
    val alarm: Boolean = false,
    val systemState: SystemState = SystemState.NORMAL,
    val activeScenarios: List<String> = emptyList(),
    val manualOverride: Boolean = false,
    val manualTorch: Boolean = false,
    val torchOn: Boolean = false,
    val torchVirtual: Boolean = true,
    val hasVibrator: Boolean = false,
    val actuatorFlash: Boolean = false,
    // Хмара (Л.Р. №3–4)
    val cloudCommand: CloudCommand? = null,
    val cloudLink: CloudLinkState = CloudLinkState.NOT_CONFIGURED,
    val sync: SyncInfo = SyncInfo(),
    // Історія (Л.Р. №5)
    val recording: Boolean = true,
    val fastRecording: Boolean = false,
    val log: List<LogEntry> = emptyList(),
)

/** Одноразові події для UI (Snackbar). */
sealed interface SystemEvent {
    data class Message(val text: String) : SystemEvent
    data class Error(val error: AppError) : SystemEvent
}

/**
 * Л.Р. №7. Ядро смарт-системи — наскрізний сценарій автоматизації:
 *
 *   Input (сенсор, Л.Р. №1) -> фільтр шуму -> Edge AI (Л.Р. №6) -> рішення (Л.Р. №4 + сценарії)
 *   -> Local Storage (Room, Л.Р. №5) -> Cloud Sync (Firebase, Л.Р. №3)
 *   -> Output: при стані CRITICAL — актуатори (Л.Р. №4) і команда на Mock-IoT реле (Л.Р. №2).
 *
 * Працює незалежно від того, який екран відкрито: екрани лише показують [state] і надсилають команди.
 */
class SmartSystem(
    private val sensors: SensorRepository,
    private val network: NetworkRepository,
    private val cloud: CloudRepository,
    private val actuators: ActuatorRepository,
    private val history: HistoryRepository,
    private val settings: SettingsRepository,
    private val processReading: ProcessSensorReadingUseCase,
    private val classify: ClassifyActivityUseCase,
    private val evaluateState: EvaluateSystemStateUseCase,
    private val recordReading: RecordReadingUseCase,
    private val syncRecords: SyncPendingRecordsUseCase,
    private val executeAction: ExecuteActionUseCase,
    private val connectRelayUseCase: ConnectRelayUseCase,
    private val scope: CoroutineScope,
    private val clock: Clock,
    private val logger: Logger,
) {
    private val _state = MutableStateFlow(
        SmartSystemState(
            hasAccelerometer = sensors.hasAccelerometer,
            hasProximity = sensors.hasProximity,
            reading = LampReading(maxRangeCm = sensors.proximityMaxRange),
            torchVirtual = actuators.isTorchVirtual,
            hasVibrator = actuators.hasVibrator,
            cloudLink = if (cloud.isConfigured) CloudLinkState.CONNECTING else CloudLinkState.NOT_CONFIGURED,
            sync = SyncInfo(
                status = if (cloud.isConfigured) SyncStatus.IDLE else SyncStatus.NOT_CONFIGURED,
                online = network.isOnlineNow(),
                configured = cloud.isConfigured,
                baseUrl = cloud.baseUrl,
            ),
        )
    )
    val state: StateFlow<SmartSystemState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<SystemEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<SystemEvent> = _events.asSharedFlow()

    private val scenarioEngine = ScenarioEngine()
    private val alarmGate = ConfirmationGate()
    private var latestRaw: FloatArray? = null
    private var scenarioActiveUntil = 0L
    private var lastAnomalyAt = Long.MIN_VALUE / 2
    private var lastLabel: ActivityState? = null
    private var demoStart = 0L
    private val jobs = mutableListOf<Job>()
    private var persistentJobsStarted = false

    // ================================================================== життєвий цикл

    /** Додаток на екрані: вмикаємо сенсори і всі цикли обробки. */
    fun start() {
        if (_state.value.running) return
        _state.update { it.copy(running = true) }
        log(LogSource.SYSTEM, "Система запущена")
        startPersistentJobs()
        jobs += scope.launch {
            runCatchingLogged("sensors") { sensors.readings().collect { process(it, clock.now()) } }
        }
        jobs += loop(SAMPLE_PERIOD_MS) { sampleForModel(clock.now()) }
        jobs += loop(INFERENCE_PERIOD_MS) { runInference(clock.now()) }
        jobs += loop(RECORD_TICK_MS) { recordTick() }
    }

    /** Додаток у фоні: зупиняємо сенсори (unregisterListener) і цикли — без витоків пам'яті і батареї. */
    fun stop() {
        jobs.forEach { it.cancel() }
        jobs.clear()
        _state.update { it.copy(running = false) }
        log(LogSource.SYSTEM, "Система на паузі (додаток у фоні)")
    }

    /** Хмарні задачі (мережа, синхронізація, команди) працюють увесь час життя процесу. */
    private fun startPersistentJobs() {
        if (persistentJobsStarted) return
        persistentJobsStarted = true
        scope.launch {
            classify.load()
                .onSuccess {
                    _state.update {
                        it.copy(
                            modelLoaded = true,
                            inputShape = classify.inputShape.toString(),
                            outputShape = classify.outputShape.toString(),
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(modelError = true) }
                    emitError(e.toAppError())
                }
        }
        scope.launch { actuators.torchOn.collect { on -> _state.update { it.copy(torchOn = on) } } }
        scope.launch {
            network.isOnline.collect { online ->
                val was = _state.value.sync.online
                _state.update { it.copy(sync = it.sync.copy(online = online)) }
                if (!online && was) {
                    log(LogSource.SYNC, "Інтернет зник — дані накопичуються в БД", ok = false)
                    _events.tryEmit(SystemEvent.Error(AppError.NoInternet))
                }
                if (online && !was) {
                    log(LogSource.SYNC, "Інтернет з'явився — синхронізація накопичених даних")
                    syncTick()
                }
            }
        }
        scope.launch {
            while (isActive) {
                delay(SYNC_PERIOD_MS)
                syncTick()
            }
        }
        if (cloud.isConfigured) startCloudStream() else log(LogSource.CLOUD, "FIREBASE_DB_URL не задано — хмара вимкнена")
    }

    // ================================================================== Input -> рішення

    /** Обробка одного знімка сенсорів (викликається для кожного onSensorChanged). */
    suspend fun process(snapshot: SensorSnapshot, now: Long) {
        snapshot.accel?.let { latestRaw = floatArrayOf(it.x, it.y, it.z) }
        val s = _state.value
        val alarmSettings = settings.alarmSettings.value
        val reading = processReading(snapshot, s.reading, alarmSettings, now)

        if (reading.level == LampLevel.SAFETY_OFF && s.reading.level != LampLevel.SAFETY_OFF) {
            message("Лампу перекинуто (нахил ${reading.tiltDeg.toInt()}°) — аварійно вимкнено")
        }

        // Порогова логіка з фільтром хибних спрацювань (умова має триматися confirmMs)
        var alarm = s.alarm
        var reason: String? = null
        if (s.autoMode && reading.hasAccelData) {
            val decision = DecisionEngine.evaluate(
                DecisionEngine.Input(reading.tiltDeg, reading.magnitude),
                wasAlarm = s.alarm,
                settings = alarmSettings,
            )
            alarm = if (s.alarm) {
                decision.alarm
            } else {
                alarmGate.update(decision.alarm, now, alarmSettings.confirmMs)
            }
            if (alarm != s.alarm) reason = decision.reason
            if (!alarm) {
                if (!decision.alarm) alarmGate.reset()
            }
        } else if (!s.autoMode) {
            alarm = false
        }
        _state.update { it.copy(reading = reading, alarm = alarm) }
        reason?.let { log(LogSource.AUTO, it, ok = !alarm) }

        // Smart-сценарії користувача
        val fired = scenarioEngine.evaluate(settings.scenarios.value, reading, now)
        if (fired.isNotEmpty()) {
            scenarioActiveUntil = now + SCENARIO_ACTIVE_MS
            _state.update { it.copy(activeScenarios = fired.map { f -> f.name }) }
            for (scenario in fired) {
                val outcome = executeAction(scenario.action)
                log(LogSource.SCENARIO, "«${scenario.name}»: ${scenario.description} → ${outcome.text}", outcome.ok)
                if (scenario.action == ScenarioAction.NOTIFY) message("Сценарій «${scenario.name}» спрацював")
                flashActuators()
            }
        } else if (now > scenarioActiveUntil && _state.value.activeScenarios.isNotEmpty()) {
            _state.update { it.copy(activeScenarios = emptyList()) }
        }
        refreshSystemState(now, reason ?: "сценарій")
        applyTorch(LogSource.AUTO)
    }

    /** Перерахунок стану системи; перехід у CRITICAL запускає реакцію Output. */
    private suspend fun refreshSystemState(now: Long, reason: String) {
        val s = _state.value
        val newState = evaluateState(s.alarm, s.prediction, now < scenarioActiveUntil)
        if (newState == s.systemState) return
        _state.update { it.copy(systemState = newState) }
        log(LogSource.SYSTEM, "Стан системи: ${s.systemState.title} → ${newState.title}", ok = newState != SystemState.CRITICAL)
        if (newState == SystemState.CRITICAL) onCritical(reason)
        reportStatus(if (newState == SystemState.CRITICAL) "critical" else "state")
    }

    /** Output: критичний стан -> вібрація, сирена, ліхтарик і вимкнення живлення через BLE-реле. */
    private suspend fun onCritical(reason: String) {
        val vibration = executeAction(ScenarioAction.VIBRATE)
        val siren = executeAction(ScenarioAction.SIREN)
        val relay = executeAction(ScenarioAction.RELAY_OFF)
        log(LogSource.AUTO, "КРИТИЧНИЙ СТАН ($reason): ${vibration.text}; ${siren.text}; ${relay.text}", ok = false)
        flashActuators()
        message("Критичний стан! $reason")
    }

    // ================================================================== Edge AI

    fun sampleForModel(now: Long) {
        val demo = _state.value.demo
        val v = if (demo == DemoSignal.OFF) latestRaw ?: return else demo.sample((now - demoStart) / 1000.0)
        classify.add(v[0], v[1], v[2])
        _state.update { it.copy(windowFill = classify.windowFill) }
    }

    suspend fun runInference(now: Long) {
        val prediction = try {
            classify() ?: return
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.e(TAG, "Помилка inference", e)
            emitError(e.toAppError())
            return
        }
        _state.update { it.copy(prediction = prediction) }

        if (prediction.state != lastLabel && prediction.confidence >= MIN_CONFIDENCE) {
            lastLabel = prediction.state
            val fast = prediction.state == ActivityState.RUNNING
            _state.update { it.copy(fastRecording = fast) }
            log(LogSource.AI, "Current Activity: ${prediction.state.english} (${(prediction.confidence * 100).toInt()}%)" +
                if (fast) " → запис у БД кожні ${RecordPolicy.FAST_INTERVAL_MS} мс" else "")
        }
        val anomaly = prediction.state == ActivityState.ANOMALY &&
            prediction.confidence >= EvaluateSystemStateUseCase.ANOMALY_CONFIDENCE
        if (anomaly && now - lastAnomalyAt > ANOMALY_COOLDOWN_MS) {
            lastAnomalyAt = now
            _state.update { it.copy(anomalyCount = it.anomalyCount + 1) }
            log(LogSource.AI, "Аномалія (${(prediction.confidence * 100).toInt()}%)", ok = false)
        }
        refreshSystemState(now, "AI: ${prediction.state.title}")
    }

    // ================================================================== Local Storage + Cloud Sync

    suspend fun recordTick() {
        val s = _state.value
        if (!s.recording || !s.reading.hasAccelData) return
        val record = SensorRecord(
            timestamp = clock.now(),
            sensorValue = s.reading.tiltDeg,
            actionTriggered = s.alarm,
            activity = s.prediction?.state?.title,
            systemState = s.systemState,
        )
        try {
            recordReading(record, s.fastRecording)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.e(TAG, "Запис у БД не вдався", e)
            emitError(e.toAppError())
        }
    }

    suspend fun syncTick() {
        val s = _state.value
        if (!cloud.isConfigured) return
        val outcome = try {
            syncRecords(online = s.sync.online)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.e(TAG, "Синхронізація не вдалась", e)
            SyncPendingRecordsUseCase.Outcome(0, 1, null, null, e.toAppError())
        }
        val previous = _state.value.sync
        val status = when {
            outcome.error == AppError.NoInternet -> SyncStatus.PENDING
            outcome.error != null -> SyncStatus.ERROR
            outcome.sent > 0 -> SyncStatus.OK
            else -> previous.status.takeIf { it == SyncStatus.OK } ?: SyncStatus.IDLE
        }
        _state.update {
            it.copy(
                sync = it.sync.copy(
                    status = status,
                    sentCount = it.sync.sentCount + outcome.sent,
                    failedCount = it.sync.failedCount + outcome.failed,
                    lastSuccessAt = if (outcome.sent > 0) clock.now() else it.sync.lastSuccessAt,
                    lastPayload = outcome.lastPayload ?: it.sync.lastPayload,
                ),
            )
        }
        if (outcome.sent > 0) log(LogSource.SYNC, "POST /sensorData → 200 OK: надіслано ${outcome.sent} (останній ключ ${outcome.lastKey})", ok = true)
        val error = outcome.error
        if (error != null && error != AppError.NoInternet && previous.status != SyncStatus.ERROR) {
            log(LogSource.SYNC, "Помилка синхронізації: ${error.userMessage}", ok = false)
            emitError(error)
        }
    }

    // ================================================================== Cloud-to-Device (Л.Р. №4)

    private var cloudJob: Job? = null

    private fun startCloudStream() {
        cloudJob?.cancel()
        cloudJob = scope.launch {
            _state.update { it.copy(cloudLink = CloudLinkState.CONNECTING) }
            cloud.getControl()
                .onSuccess { current -> if (current == null) cloud.putControl(CloudCommand()) }
                .onFailure { logger.e(TAG, "GET /control", it) }
            var attempt = 0
            while (isActive) {
                cloud.controlStream()
                    .retryWhen { cause, _ ->
                        attempt++
                        val wait = min(30_000L, 2_000L * attempt)
                        logger.e(TAG, "Потік /control обірвався, повтор через $wait мс", cause)
                        _state.update { it.copy(cloudLink = CloudLinkState.ERROR) }
                        delay(wait)
                        _state.update { it.copy(cloudLink = CloudLinkState.CONNECTING) }
                        true
                    }
                    .collect { command ->
                        attempt = 0
                        onCloudCommand(command)
                    }
                delay(2_000)
            }
        }
    }

    suspend fun onCloudCommand(command: CloudCommand) {
        val previous = _state.value.cloudCommand
        _state.update { it.copy(cloudCommand = command, cloudLink = CloudLinkState.LIVE) }
        if (previous == null || previous != command) {
            log(LogSource.CLOUD, "control: led_status=${command.ledStatus}, led_color=${command.ledColor}, siren=${command.siren}")
        }
        if (command.siren && previous?.siren != true) {
            val outcome = executeAction(ScenarioAction.SIREN)
            log(LogSource.CLOUD, "Сирена з хмари: ${outcome.text}", outcome.ok)
            flashActuators()
        }
        if (previous != null && previous.ledStatus != command.ledStatus) {
            message("Команда з хмари: лампа ${if (command.ledStatus) "ON" else "OFF"}")
        }
        applyTorch(LogSource.CLOUD)
    }

    // ================================================================== команди від екранів

    fun toggleLock() {
        val r = _state.value.reading
        when {
            r.isLocked -> {
                _state.update { it.copy(reading = r.copy(lockedLevel = null)) }
                message("Яскравість знову керується рукою")
            }
            r.level == LampLevel.SAFETY_OFF -> message("Не можна зафіксувати: лампа в аварійному режимі")
            else -> {
                _state.update { it.copy(reading = r.copy(lockedLevel = r.level)) }
                message("Яскравість зафіксовано: ${r.level.brightness}%")
            }
        }
    }

    fun setDemo(demo: DemoSignal) {
        classify.clear()
        demoStart = clock.now()
        _state.update { it.copy(demo = demo, windowFill = 0) }
        log(LogSource.AI, "Джерело даних для моделі: ${demo.title}")
    }

    fun setAutoMode(enabled: Boolean) {
        alarmGate.reset()
        _state.update { it.copy(autoMode = enabled, alarm = if (enabled) it.alarm else false) }
        log(LogSource.MANUAL, if (enabled) "Автоматику увімкнено" else "Автоматику вимкнено")
        applyTorch(LogSource.MANUAL)
    }

    fun setManualOverride(enabled: Boolean) {
        _state.update { it.copy(manualOverride = enabled) }
        log(LogSource.MANUAL, if (enabled) "Ручний режим: керування перехоплено" else "Ручний режим вимкнено")
        applyTorch(LogSource.MANUAL)
    }

    fun setManualTorch(on: Boolean) {
        _state.update { it.copy(manualTorch = on, manualOverride = true) }
        log(LogSource.MANUAL, "Ліхтарик вручну: ${if (on) "ON" else "OFF"}")
        applyTorch(LogSource.MANUAL)
    }

    fun runAction(action: ScenarioAction) {
        scope.launch {
            val outcome = executeAction(action)
            log(LogSource.MANUAL, outcome.text, outcome.ok)
            if (!outcome.ok && action == ScenarioAction.RELAY_OFF) emitError(AppError.BleNotConnected)
            flashActuators()
        }
    }

    fun sendRelay(on: Boolean) {
        scope.launch {
            val outcome = executeAction.sendRelay(on)
            log(LogSource.BLE, outcome.text, outcome.ok)
            if (!outcome.ok) emitError(AppError.BleNotConnected)
        }
    }

    fun connectRelay() {
        scope.launch {
            log(LogSource.BLE, "Пошук реле LPNU-SmartRelay-22…")
            connectRelayUseCase()
                .onSuccess { log(LogSource.BLE, it, ok = true); message(it) }
                .onFailure { e ->
                    logger.e(TAG, "Підключення до реле", e)
                    log(LogSource.BLE, "Не вдалося підключитися до реле", ok = false)
                    emitError(e.toAppError())
                }
        }
    }

    fun syncNow() {
        scope.launch { syncTick() }
    }

    fun setRecording(enabled: Boolean) {
        recordReading.reset()
        _state.update { it.copy(recording = enabled) }
    }

    fun clearHistory() {
        scope.launch {
            runCatchingLogged("clear") {
                history.clear()
                recordReading.reset()
                message("Історію очищено")
            }
        }
    }

    fun reconnectCloud() {
        if (cloud.isConfigured) startCloudStream()
    }

    fun clearLog() = _state.update { it.copy(log = emptyList()) }

    // ================================================================== допоміжне

    /** Ліхтарик: ручний режим > (тривога АБО критичний стан АБО led_status з хмари). */
    private fun applyTorch(source: LogSource) {
        val s = _state.value
        val desired = if (s.manualOverride) {
            s.manualTorch
        } else {
            s.alarm || s.systemState == SystemState.CRITICAL || s.cloudCommand?.ledStatus == true
        }
        if (desired != actuators.torchOn.value) {
            val hardware = actuators.setTorch(desired)
            log(source, "Ліхтарик ${if (desired) "ON" else "OFF"} (${if (hardware) "CameraManager.setTorchMode" else "віртуальний"})")
            reportStatus(source.name.lowercase())
        }
    }

    private fun reportStatus(source: String) {
        if (!cloud.isConfigured) return
        val s = _state.value
        scope.launch {
            cloud.reportStatus(
                DeviceReport(
                    torchOn = actuators.torchOn.value,
                    alarm = s.alarm,
                    systemState = s.systemState,
                    activity = s.prediction?.state?.title,
                    lampColor = s.cloudCommand?.takeIf { it.ledStatus }?.ledColor,
                    lastCommand = source,
                    updatedAt = clock.now(),
                ),
            ).onFailure { logger.e(TAG, "PATCH /device_status", it) }
        }
    }

    private fun flashActuators() {
        scope.launch {
            _state.update { it.copy(actuatorFlash = true) }
            delay(2_000)
            _state.update { it.copy(actuatorFlash = false) }
        }
    }

    private fun loop(periodMs: Long, block: suspend () -> Unit): Job = scope.launch {
        while (isActive) {
            delay(periodMs)
            runCatchingLogged("loop") { block() }
        }
    }

    private suspend fun runCatchingLogged(where: String, block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.e(TAG, "Помилка ($where)", e)
            emitError(e.toAppError())
        }
    }

    private fun log(source: LogSource, text: String, ok: Boolean? = null) {
        logger.d(TAG, "${source.name} | $text")
        _state.update { it.copy(log = (it.log + LogEntry(clock.now(), source, text, ok)).takeLast(MAX_LOG)) }
    }

    private fun message(text: String) {
        _events.tryEmit(SystemEvent.Message(text))
    }

    private fun emitError(error: AppError) {
        _events.tryEmit(SystemEvent.Error(error))
    }

    companion object {
        const val TAG = "SmartLampSystem"
        const val SAMPLE_PERIOD_MS = 50L
        const val INFERENCE_PERIOD_MS = 250L
        const val RECORD_TICK_MS = 250L
        const val SYNC_PERIOD_MS = 5_000L
        const val SCENARIO_ACTIVE_MS = 3_000L
        const val ANOMALY_COOLDOWN_MS = 5_000L
        const val MIN_CONFIDENCE = 0.6f
        const val MAX_LOG = 80
    }
}
