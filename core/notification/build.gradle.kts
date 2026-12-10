plugins {
    id("darshanmakwana.plugin.android.library")
    id("darshanmakwana.plugin.kotlin.basic")
    id("darshanmakwana.plugin.di")
}

android {
    namespace = "com.darshanmakwana.expensemanager.core.notification"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:repository"))
    implementation(project(":core:datastore"))
    implementation(project(":core:domain"))

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.work.ktx)
}