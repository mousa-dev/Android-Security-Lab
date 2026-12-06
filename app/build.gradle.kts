plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.mahmoud.securitylab"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mahmoud.securitylab"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0-stage0-vulnerable"

        // ⚠️ STAGE 0 VULNERABILITY (Session 2): Paid secret key embedded directly in BuildConfig!
        // Open the Release APK in JADX -> BuildConfig.class to see this in plain text.
        buildConfigField(
            "String",
            "PAID_API_KEY",
            "\"sk_live_DEMO_EXPOSED_IN_BUILDCONFIG_998877\""
        )
    }

    buildTypes {
        release {
            // ⚠️ STAGE 0 VULNERABILITY (Session 1): R8 minification & shrinking are DISABLED!
            isMinifyEnabled = false
            isShrinkResources = false
            isDebuggable = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Signed with debug keystore ONLY so the team can easily build & inspect assembleRelease
            signingConfig = signingConfigs.getByName("debug")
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
}

dependencies {
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.1")
    implementation("androidx.activity:activity-compose:1.11.0")

    implementation(platform("androidx.compose:compose-bom:2025.10.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Room (Stage 0: Plain unencrypted SQLite -> Stage 4: SQLCipher)
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    // OkHttp (Stage 0: Body logging + No Pinning -> Stage 3: Pinning + Safe Logging)
    implementation("com.squareup.okhttp3:okhttp:4.10.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.10.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
