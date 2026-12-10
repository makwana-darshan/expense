plugins {
    id("darshanmakwana.plugin.android.feature")
    id("darshanmakwana.plugin.kotlin.basic")
    id("darshanmakwana.plugin.compose")
    id("darshanmakwana.plugin.di")
}

android {
    namespace = "com.darshanmakwana.expensemanager.feature.budget"
}

dependencies {
    implementation(project(":core:settings"))

    implementation(project(":feature:account"))
    implementation(project(":feature:transaction"))
}
