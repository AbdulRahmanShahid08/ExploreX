plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    // Updated Hilt to a newer version to fix the yellow warning
    id("com.google.dagger.hilt.android") version "2.51.1" apply false
}