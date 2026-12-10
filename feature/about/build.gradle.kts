plugins {
    id("darshanmakwana.plugin.android.feature")
    id("darshanmakwana.plugin.kotlin.basic")
    id("darshanmakwana.plugin.compose")
    id("darshanmakwana.plugin.di")
}

android {
    namespace = "com.darshanmakwana.expensemanager.feature.about"
}

dependencies {
    // Licences are shown by our own screens (licenses/), reading the files the oss-licenses
    // Gradle plugin generates; Google's play-services-oss-licenses UI isn't used any more.
}
