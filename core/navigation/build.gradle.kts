plugins {
    id("darshanmakwana.plugin.android.library")
    id("darshanmakwana.plugin.kotlin.basic")
    id("darshanmakwana.plugin.compose")
    id("darshanmakwana.plugin.di")
    kotlin("plugin.serialization")
}

android {
    namespace = "com.darshanmakwana.expensemanager.core.navigation"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(project(":core:designsystem"))
    // Came through com.naveenapps:designsystem until 1.4.36; NavController is part of this module's API.
    api(libs.androidx.navigation.compose)
}