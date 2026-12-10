package com.darshanmakwana.buildsrc.plugins

import com.android.build.api.dsl.ApplicationExtension
import com.darshanmakwana.buildsrc.extensions.appVersion
import com.darshanmakwana.buildsrc.extensions.configureAndroid
import com.darshanmakwana.buildsrc.extensions.configureAndroidAppVersion
import com.darshanmakwana.buildsrc.extensions.configureJacoco
import com.darshanmakwana.buildsrc.extensions.configureKotlinAndroid
import com.darshanmakwana.buildsrc.extensions.configureTestOptions
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

class AndroidAppBasicConfigPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply(plugin = "com.android.application")
                // No org.jetbrains.kotlin.android: AGP 9 compiles Kotlin itself (built-in Kotlin).
                apply(plugin = "jacoco")
            }

            val version = appVersion()
            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                configureAndroid()
                configureAndroidAppVersion(version)
                configureTestOptions(this)
                configureJacoco()
            }
        }
    }
}
