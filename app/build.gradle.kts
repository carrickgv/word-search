import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val buildNumber = (System.getenv("VERSION_CODE") ?: "1").toInt()

android {
    namespace = "app.wordseeker"
    compileSdk = 35

    defaultConfig {
        applicationId = "app.wordseeker"
        minSdk = 26
        targetSdk = 35
        versionCode = buildNumber
        versionName = "1.0.$buildNumber"
    }

    signingConfigs {
        create("release") {
            // A dedicated sideload key ships with the repo so every build can update the
            // previous install. Override with your own key via these environment variables.
            storeFile = file(System.getenv("KEYSTORE_FILE") ?: "sideload.keystore")
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "wordseeker"
            keyAlias = System.getenv("KEY_ALIAS") ?: "wordseeker"
            keyPassword = System.getenv("KEY_PASSWORD") ?: "wordseeker"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

tasks.withType<Test>().configureEach {
    // Screenshot tests (src/testDebug) write PNGs to app/build/screenshots.
    systemProperty("roborazzi.test.record", "true")
    maxHeapSize = "2g"
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.04.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    testImplementation("junit:junit:4.13.2")

    // JVM screenshot tests of the real UI (debug variant only).
    testDebugImplementation("org.robolectric:robolectric:4.15.1")
    testDebugImplementation("io.github.takahirom.roborazzi:roborazzi:1.43.0")
    testDebugImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.43.0")
    testDebugImplementation(composeBom)
    testDebugImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
