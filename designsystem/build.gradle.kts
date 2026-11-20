plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

// The shared design system: tokens, component styles, icons and status helpers.
// Apps consume it as a library module. An app overrides the brand tokens (ds_brand_*)
// by defining resources with the same names in its own res folder.
android {
    namespace = "com.hcworks.designsystem"
    compileSdk = 36

    defaultConfig {
        minSdk = 25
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
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("com.google.android.material:material:1.11.0")
}
