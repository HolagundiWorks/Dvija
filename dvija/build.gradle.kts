import java.util.Properties

// Dwija: daily Nityanushthana companion (Final Developer Specification v1.1).
// Jetpack Compose, Material 3, Room and DataStore. Offline only: no internet permission.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val uploadProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "com.hcworks.madhvadvija"
    compileSdk = 36

    defaultConfig {
        applicationId = "in.hcworks.madhvadvija"
        minSdk = 25
        targetSdk = 36
        versionCode = 2
        versionName = "2.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Base URL of the static Panchanga API: the `data` folder of the Panchanga API Engine repository
        // (github.com/HolagundiWorks/Panchanga-API-Engine), read directly from GitHub with no server. Override with the
        // Gradle property panchangaApiBaseUrl or the environment variable PANCHANGA_API_BASE_URL (for example a local
        // copy of `data` served at http://10.0.2.2:8000 for the emulator). Set it to "" to turn online calculation off.
        val panchangaApiBaseUrl = (findProperty("panchangaApiBaseUrl") as String?)
            ?: System.getenv("PANCHANGA_API_BASE_URL")
            ?: "https://raw.githubusercontent.com/HolagundiWorks/Panchanga-API-Engine/main/data"
        buildConfigField("String", "PANCHANGA_API_BASE_URL", "\"$panchangaApiBaseUrl\"")
    }

    signingConfigs {
        create("upload") {
            if (uploadProps.containsKey("storeFile")) {
                storeFile = file(uploadProps.getProperty("storeFile"))
                storePassword = uploadProps.getProperty("storePassword")
                keyAlias = uploadProps.getProperty("keyAlias")
                keyPassword = uploadProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (uploadProps.containsKey("storeFile")) signingConfig = signingConfigs.getByName("upload")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.navigation:navigation-compose:2.8.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // Durable practice records (Room) and small settings and the onboarding draft (DataStore).
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation(project(":designsystem"))

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")

    // Instrumented tests run the Room repositories against an in-memory database on a device.
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.room:room-testing:2.6.1")
}

// Room exports each schema version here. The migration test reads these files from the test assets.
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

android.sourceSets.getByName("androidTest").assets.srcDirs("$projectDir/schemas")
