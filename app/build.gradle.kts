plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)  // ← ADD THIS LINE
}

android {
    namespace = "com.andila98.cvsfilterapplication"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.andila98.cvsfilterapplication"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget("11"))
    }
}

dependencies {

    // Core & Lifecycle
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    // Dependency Injection - Koin
    implementation(libs.bundles.koin)

    // ============ ROOM DATABASE ============
    implementation(libs.bundles.room)  // ← ADD THIS (uses the new bundle)
    ksp(libs.androidx.room.compiler)   // ← ADD THIS - CRITICAL FOR CODE GENERATION

    // ============ COROUTINES ============
    implementation(libs.bundles.coroutines)  // ← ADD THIS (uses the new bundle)


    // ============ LOCAL UNIT TESTING ============
    testImplementation(libs.bundles.unit.testing)

    // ============ INSTRUMENTED / UI TESTING ============
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.bundles.ui.testing)

    // ============ DEBUGGING TOOLS ============
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

}