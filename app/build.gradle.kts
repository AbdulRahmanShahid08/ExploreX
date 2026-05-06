import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-kapt")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.rafay2003.explorex" // Make sure this matches your package name
    compileSdk = 36

    defaultConfig {
        applicationId = "com.rafay2003.explorex"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // --- READ API KEY FROM local.properties ---
        val localProperties = Properties()
        val localPropertiesFile = rootProject.file("local.properties")
        if (localPropertiesFile.exists()) {
            localProperties.load(FileInputStream(localPropertiesFile))
        }
        buildConfigField(
            "String",
            "UNSPLASH_ACCESS_KEY",
            "\"${localProperties.getProperty("UNSPLASH_ACCESS_KEY")}\""
        )
        // -------------------------------------------
    }

    buildFeatures {
        buildConfig = true // Enables the BuildConfig file for the API key
        viewBinding = true // We will use ViewBinding for the UI
    }

    // It's good practice to include Java 8 compatibility for these modern libraries
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // 1. Retrofit & Network (For API Calls)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")

    // 2. Room Database (For Offline Caching)
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    implementation("androidx.room:room-paging:$roomVersion")
    kapt("androidx.room:room-compiler:$roomVersion")

    // 3. Paging 3 (For Smooth FB-like Scrolling)
    implementation("androidx.paging:paging-runtime-ktx:3.2.1")

    // 4. Coil (For Loading Images efficiently)
    implementation("io.coil-kt:coil:2.5.0")

    // 5. Hilt (For Clean Architecture Dependency Injection) - Matched to 2.51.1
    implementation("com.google.dagger:hilt-android:2.51.1")
    kapt("com.google.dagger:hilt-android-compiler:2.51.1")

    // ViewModel & LiveData
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
  implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}