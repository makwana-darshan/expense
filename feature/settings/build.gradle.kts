plugins {
    id("darshanmakwana.plugin.android.feature")
    id("darshanmakwana.plugin.kotlin.basic")
    id("darshanmakwana.plugin.compose")
    id("darshanmakwana.plugin.di")
}

android {
    namespace = "com.darshanmakwana.expensemanager.feature.settings"
}

dependencies {
    // Google's authorization dialog for the optional Drive backup (an Activity-bound consent flow).
    implementation(libs.google.play.services.auth)
    // Credential Manager for Google Sign-In (multi-device cloud sync).
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(project(":feature:export"))
    implementation(project(":feature:filter"))
    implementation(project(":feature:reminder"))
    implementation(project(":feature:theme"))
    implementation(project(":feature:language"))
    implementation(project(":feature:about"))
}
