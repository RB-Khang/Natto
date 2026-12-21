plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// The commit the APK was built from ("-dirty" = uncommitted changes), shown in About.
val gitCommit: String = runCatching {
    providers.exec { commandLine("git", "describe", "--always", "--dirty", "--abbrev=7") }.standardOutput.asText.get().trim()
}.getOrNull()?.ifEmpty { null } ?: "unknown"

android {
    namespace = "dev.natto.app"
    compileSdk = 35
    ndkVersion = "27.3.13750724"   // r27d LTS, as Miso; the synth (TinySoundFont) is C, built by CMake

    defaultConfig {
        applicationId = "dev.natto.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 14
        versionName = "0.12.0"
        buildConfigField("String", "GIT_COMMIT", "\"$gitCommit\"")
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }   // the phone + an emulator
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    // The piano soundfont is copied to filesDir and loaded from there: keep it stored, not deflated.
    androidResources { noCompress += "sf2" }

    buildTypes {
        debug {
            // Same as Tofu/Miso: the debug APK is the one that goes to the phone; non-debuggable runs
            // Kotlin much faster on ART.
            isDebuggable = false
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(project(":core"))

    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation(platform("androidx.compose:compose-bom:2024.10.01"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
