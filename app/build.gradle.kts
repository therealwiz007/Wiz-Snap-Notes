plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.wizlabs.snapnotes"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.wizlabs.snapnotes"
        minSdk = 29
        targetSdk = 36
        versionCode = 6
        versionName = "2.0.0"
        // Ship only the 12 app languages (drops dozens of unused library translations).
        resourceConfigurations += listOf("en", "hi", "es", "pt-rBR", "in", "ar", "ru", "tr", "vi", "fr", "de", "bn")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // CI signs with the KEYSTORE_* secrets (Snap Notes keeps its registered upload key).
            // Local builds without them stay unsigned; the common-key file is never read or copied here.
            val ks = System.getenv("KEYSTORE_FILE")
            if (!ks.isNullOrBlank()) {
                signingConfig = signingConfigs.create("release") {
                    storeFile = file(ks)
                    storePassword = System.getenv("KEYSTORE_PASSWORD")
                    keyAlias = System.getenv("KEY_ALIAS")
                    keyPassword = System.getenv("KEY_PASSWORD")
                }
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    testOptions { unitTests.isReturnDefaultValues = true }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.02.00")
    implementation(composeBom)
    // Installs bundled baseline profiles on sideloaded installs too: faster start, smoother first scrolls.
    implementation("androidx.profileinstaller:profileinstaller:1.4.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Pulled in transitively at an old version by CameraX; Play flags that as outdated.
    implementation("androidx.fragment:fragment:1.8.6")

    val camerax = "1.4.2"
    implementation("androidx.camera:camera-core:$camerax")
    implementation("androidx.camera:camera-camera2:$camerax")
    implementation("androidx.camera:camera-lifecycle:$camerax")
    implementation("androidx.camera:camera-view:$camerax")

    implementation("androidx.exifinterface:exifinterface:1.4.0")
    implementation("androidx.core:core-splashscreen:1.0.1")

    // Google sign-in for the optional Drive backup (drive.file scope only).
    implementation("com.google.android.gms:play-services-auth:21.4.0")

    // Play in-app updates + review for the shared wiz-update popup (flexible, never blocks).
    implementation("com.google.android.play:app-update:2.1.0")
    implementation("com.google.android.play:review:2.0.2")

    testImplementation("junit:junit:4.13.2")
}
