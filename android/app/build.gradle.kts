import java.util.Properties

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.viddown"
    compileSdk = 36
    buildToolsVersion = "35.0.0"

    defaultConfig {
        applicationId = "com.viddown.app"
        minSdk = 29
        targetSdk = 35
        versionCode = 11
        versionName = "1.5.0"

        // Pixel 9 Pro XL (arm64). Diğer mimariler APK boyutunu gereksiz büyütür.
        ndk { abiFilters += listOf("arm64-v8a") }
    }

    // İmza: android/keystore.properties (varsa, kişisel) veya depodaki android/keystore/signing.properties.
    // Anahtar depoda tutulduğu için her ortamdan aynı imzayla derlenir; böylece güncellemeler
    // mevcut kurulumun üstüne ayarlar korunarak kurulur.
    val ksFile = listOf(rootProject.file("keystore.properties"), rootProject.file("keystore/signing.properties"))
        .firstOrNull { it.exists() }
    val ksProps = Properties().apply { if (ksFile != null) ksFile.inputStream().use { load(it) } }
    val hasKeystore = ksFile != null && ksProps.getProperty("storeFile") != null
    fun ksStore(): File {
        val f = File(ksProps.getProperty("storeFile"))
        return if (f.isAbsolute) f else File(ksFile!!.parentFile, f.path)
    }

    signingConfigs {
        if (hasKeystore) {
            create("release") {
                storeFile = ksStore()
                storePassword = ksProps.getProperty("storePassword")
                keyAlias = ksProps.getProperty("keyAlias")
                keyPassword = ksProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false      // yt-dlp/Jackson yansıma kullandığı için kapalı
            isShrinkResources = false
            if (hasKeystore) signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        // youtubedl-android, python/ffmpeg ikililerini yerel kütüphane klasöründen çalıştırır.
        jniLibs { useLegacyPackaging = true }
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1,LICENSE*,NOTICE*}" }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }

    testOptions { unitTests.isReturnDefaultValues = true }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.documentfile:documentfile:1.1.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("io.coil-kt:coil-compose:2.7.0")

    // yt-dlp + Python + QuickJS (YouTube şifre çözümü) + FFmpeg (MP3 dönüştürme / birleştirme)
    implementation("io.github.junkfood02.youtubedl-android:library:0.18.1")
    implementation("io.github.junkfood02.youtubedl-android:ffmpeg:0.18.1")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20250517")
}
