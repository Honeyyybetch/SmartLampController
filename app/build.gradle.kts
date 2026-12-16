import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")   // Л.Р. №5: генерація коду Room
    jacoco                          // Л.Р. №7: звіт покриття юніт-тестами
}

// Л.Р. №3: адреса бази Firebase береться з local.properties (не з коду і не з Git)
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val firebaseDbUrl: String = localProps.getProperty("FIREBASE_DB_URL", "")

// Л.Р. №7: ключ підпису release-збірки береться з keystore.properties (файл НЕ додається в Git)
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val hasReleaseKey = keystoreProps.getProperty("storeFile") != null

android {
    namespace = "com.lpnu.smartlamp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.lpnu.smartlamp"
        minSdk = 31          // Android 12.0+ (вимога лабораторної)
        targetSdk = 35
        versionCode = 7
        versionName = "7.0"

        buildConfigField("String", "FIREBASE_DB_URL", "\"$firebaseDbUrl\"")
    }

    signingConfigs {
        create("release") {
            if (hasReleaseKey) {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        // debug: окремий applicationId (можна встановити поруч з release), логи в Logcat, покриття тестами
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            enableUnitTestCoverage = true
            resValue("string", "app_name", "Smart Lamp DEBUG")
            buildConfigField("boolean", "LOGS_ENABLED", "true")
        }
        // release: без логів, R8 (зменшення і обфускація коду), підпис ключем для Google Play (.aab)
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            resValue("string", "app_name", "Smart Lamp")
            buildConfigField("boolean", "LOGS_ENABLED", "false")
            if (hasReleaseKey) signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    // Л.Р. №6: модель .tflite не стискається, щоб її можна було відобразити в пам'ять (memory-map)
    androidResources {
        noCompress += "tflite"
    }
    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Л.Р. №3–4: мережа (Retrofit 2 + Gson + OkHttp)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Л.Р. №5: локальна БД Room + графіки
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // Л.Р. №6: TensorFlow Lite (on-device ML)
    implementation("org.tensorflow:tensorflow-lite:2.16.1")

    // Л.Р. №7: Dependency Injection — Koin
    implementation(platform("io.insert-koin:koin-bom:3.5.6"))
    implementation("io.insert-koin:koin-android")
    implementation("io.insert-koin:koin-androidx-compose")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    testImplementation("com.google.code.gson:gson:2.11.0")
}

// Л.Р. №7: звіт покриття (./gradlew jacocoTestReport).
// Рахується бізнес-логіка: domain, core і чисті класи data (BLE-мок, мапери, парсер).
// UI (Compose), DI та класи, що напряму працюють з Android API, не враховуються.
tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    group = "verification"
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
    val classes = fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
        include(
            "com/lpnu/smartlamp/core/**",
            "com/lpnu/smartlamp/domain/**",
            "com/lpnu/smartlamp/data/ble/**",
            "com/lpnu/smartlamp/data/remote/mapper/**",
            "com/lpnu/smartlamp/data/remote/sse/**",
            "com/lpnu/smartlamp/data/remote/CloudConfig*",
            "com/lpnu/smartlamp/data/settings/SettingsMapper*",
        )
    }
    classDirectories.setFrom(classes)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(
        fileTree(layout.buildDirectory) {
            include("outputs/unit_test_code_coverage/debugUnitTest/*.exec", "jacoco/testDebugUnitTest.exec")
        },
    )
}
