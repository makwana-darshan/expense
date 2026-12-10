plugins {
    id("darshanmakwana.plugin.android.feature")
    id("darshanmakwana.plugin.kotlin.basic")
    id("darshanmakwana.plugin.compose")
    id("darshanmakwana.plugin.di")
}

android {
    namespace = "com.darshanmakwana.expensemanager.feature.dashboard"
}

dependencies {
    implementation(project(":feature:account"))
    implementation(project(":feature:debt"))
    implementation(project(":feature:filter"))
    implementation(project(":feature:transaction"))
    // Home's "Daily reminders are off" banner turns the reminder on and schedules it.
    implementation(project(":core:notification"))
    // Streak card flame icon (R8 strips the unused icons from release builds).
    implementation(libs.androidx.compose.material.iconsExtended)
    implementation(libs.androidx.compose.material3)
}
