plugins {
    id("darshanmakwana.plugin.android.feature")
    id("darshanmakwana.plugin.kotlin.basic")
    id("darshanmakwana.plugin.compose")
    id("darshanmakwana.plugin.di")
}

android {
    namespace = "com.darshanmakwana.expensemanager.feature.currency"
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(project(":feature:country"))
    implementation(project(":core:settings"))
}