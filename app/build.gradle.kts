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
        versionCode = 2
        versionName = "1.1-stage1-r8-rasp"

        // ⚠️ STILL EXPOSED IN STAGE 1 (Fixed in Stage 2 — Session 2):
        // Notice in JADX that even WITH R8 enabled, BuildConfig strings survive as plain text!
        buildConfigField(
            "String",
            "PAID_API_KEY",
            "\"sk_live_DEMO_EXPOSED_IN_BUILDCONFIG_998877\""
        )
    }

    buildTypes {
        release {
            // ✅ STAGE 1 HARDENING (Session 1):
            // R8 Full Mode (AGP 9 default) + Code & Resource Shrinking + Name Obfuscation
            isMinifyEnabled = true
            isShrinkResources = true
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
