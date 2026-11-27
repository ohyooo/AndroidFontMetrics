@file:Suppress("UnstableApiUsage")

plugins {
    alias(libs.plugins.agp)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "net.studymongolian.fontmetrics.compose"
    compileSdk {
        version = release(libs.versions.compile.sdk.get().toInt()) {
            minorApiLevel = libs.versions.compile.minor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "net.studymongolian.fontmetrics.compose"
        // Current Compose Material3 requires API 24; the View app still uses API 23.
        minSdk = libs.versions.compose.min.sdk.get().toInt()
        targetSdk = libs.versions.target.sdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
    }

    sourceSets.named("main") {
        res.directories.add("../shared-fonts/src/main/res")
        assets.directories.add("../shared-fonts/src/main/assets")
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
}
