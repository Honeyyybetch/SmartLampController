# Smart Lamp Controller — варіант 22 (Л.Р. №1–7)

Цілісна смарт-система «розумна лампа»: Kotlin, Jetpack Compose, Clean Architecture + MVI, Koin, Room,
Retrofit/Firebase, TensorFlow Lite, Coroutines. minSdk 31.

## Наскрізний сценарій (Л.Р. №7)

```
Сенсор (Л.Р.1) → фільтр шуму → Edge AI (Л.Р.6) → рішення: пороги + сценарії
   → Room (Л.Р.5) → Firebase (Л.Р.3)
   → CRITICAL: вібрація + сирена + ліхтарик (Л.Р.4) і RELAY=OFF на BLE-реле (Л.Р.2)
```
Ядро — `domain/system/SmartSystem.kt`.

## Запуск

1. Проєкт має лежати в папці **без кирилиці і пробілів**, напр. `D:\SmartLamp\SmartLampController`.
2. `local.properties`: `FIREBASE_DB_URL=https://…firebasedatabase.app/`
3. Android Studio → Open → Sync → ▶ Run (варіант збірки `debug`).

## Структура (Clean Architecture + MVI)

```
app/src/main/java/com/lpnu/smartlamp/
├── SmartLampApp.kt, MainActivity.kt
├── core/            Logger, AppError («Something went wrong» для технічних помилок), Dispatchers, Clock
├── di/              Koin: CoreModule, DataModule, DomainModule, PresentationModule
├── domain/          ЧИСТИЙ Kotlin, без Android
│   ├── model/       LampReading, SensorRecord, AlarmSettings, SmartScenario, ActivityState, SystemState, ble/…
│   ├── repository/  інтерфейси: Sensor, History, Cloud, Network, Ble, Actuator, Settings, ActivityClassifier
│   ├── logic/       LampLogic, DecisionEngine, NoiseFilter, RecordPolicy, ScenarioEngine, InputValidator, ml/…
│   ├── usecase/     ProcessSensorReading, ClassifyActivity, EvaluateSystemState, RecordReading,
│   │                SyncPendingRecords, ExecuteAction, ConnectRelay, SaveAlarmSettings, ManageScenarios
│   └── system/      SmartSystem — оркестратор усього сценарію
├── data/            реалізації репозиторіїв
│   ├── sensor/      SensorDataSource (SensorManager), SensorRepositoryImpl
│   ├── local/       db/AppDatabase, dao/SensorRecordDao, entity/SensorRecordEntity, mapper/, HistoryRepositoryImpl
│   ├── remote/      api/FirebaseApi, dto/, mapper/, sse/FirebaseStreamParser, CloudRepositoryImpl
│   ├── settings/    SettingsRepositoryImpl (SharedPreferences + Gson), Dto, Mapper
│   ├── ble/         MockBleScanner, MockBleConnector, VirtualSmartRelay, BleRepositoryImpl
│   ├── actuator/    SmartActuator (CameraManager, VibratorManager, ToneGenerator)
│   ├── ml/          TfLiteActivityClassifier
│   ├── network/     NetworkRepositoryImpl
│   ├── error/       ErrorMapper
│   └── logging/     AndroidLogger (лише debug)
└── presentation/    MVI: для кожного екрана Contract (State + Intent) / ViewModel / Screen / components/
    ├── common/      mvi/MviViewModel, UiEffect; components/ SectionCard, StatusDot, LogConsoleCard…
    ├── root/        RootScreen (вкладки, Snackbar, життєвий цикл)
    ├── dashboard/   Л.Р.7 — головний екран
    ├── lamp/ ble/ cloud/ control/ analytics/   Л.Р.1–5
    ├── scenarios/   Л.Р.7 — власні пороги і Smart-сценарії
    ├── preview/     тестові дані для @Preview
    └── theme/
```
Один компонент — один файл, у кожному є `@Preview`.

## Збірки

| | debug | release |
|---|---|---|
| applicationId | com.lpnu.smartlamp.debug | com.lpnu.smartlamp |
| Логи (Logcat) | так | ні |
| R8 (minify) | ні | так |
| Підпис | debug-ключ | keystore.properties |

Підписаний `.aab`: Build → Generate Signed App Bundle (або `keystore.properties` + `./gradlew bundleRelease`).

## Тести

`./gradlew testDebugUnitTest jacocoTestReport` → звіт `app/build/reports/jacoco/jacocoTestReport/html/index.html`.
