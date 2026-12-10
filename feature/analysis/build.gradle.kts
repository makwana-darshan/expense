plugins {
    id("darshanmakwana.plugin.android.feature")
    id("darshanmakwana.plugin.kotlin.basic")
    id("darshanmakwana.plugin.compose")
    id("darshanmakwana.plugin.di")
}

android {
    namespace = "com.darshanmakwana.expensemanager.feature.analysis"
}

dependencies {
    implementation(project(":feature:filter"))
    implementation(project(":feature:transaction"))

    // Vico 3: the compose artifact now holds the whole chart API (there's no separate core);
    // compose-m3 maps the app's Material 3 colours onto the chart (rememberM3VicoTheme).
    implementation(libs.vico.compose)
    implementation(libs.vico.compose.m3)
}
