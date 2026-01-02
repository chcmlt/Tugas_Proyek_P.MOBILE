plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-kapt")
}

android {
    namespace = "com.nisa.tugasproyek"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.nisa.tugasproyek"
        minSdk = 24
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
    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures{
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.7")
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // --- PERBAIKAN DEPENDENSI ROOM ---
    // 1. Ganti room.common.jvm dengan room.runtime
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    // 2. Gunakan kapt sekali saja dengan alias dari libs
    kapt(libs.androidx.room.compiler)
    // 3. Hapus baris kapt yang di-hardcode
    // kapt("androidx.room:room-compiler:2.6.1") <-- HAPUS BARIS INI

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
