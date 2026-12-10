plugins {
    id("darshanmakwana.plugin.android.feature")
    id("darshanmakwana.plugin.kotlin.basic")
    id("darshanmakwana.plugin.compose")
    id("darshanmakwana.plugin.di")
}

android {
    namespace = "com.darshanmakwana.expensemanager.feature.country"

    testOptions {
        unitTests {
            // For Robolectric
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    androidTestImplementation(libs.androidx.compose.ui.test)
    androidTestImplementation(libs.androidx.test.espresso.core)
    debugImplementation(libs.androidx.compose.ui.testManifest)
}
