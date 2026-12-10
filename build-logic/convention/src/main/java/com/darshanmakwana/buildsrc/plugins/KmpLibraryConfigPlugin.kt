package com.darshanmakwana.buildsrc.plugins

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.darshanmakwana.buildsrc.extensions.COMPILE_SDK
import com.darshanmakwana.buildsrc.extensions.MIN_SDK
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * `darshanmakwana.plugin.kmp.library`: Android library configured through AGP 9's
 * `com.android.kotlin.multiplatform.library` plugin (`commonMain`/`androidMain`).
 *
 * - Namespace from the module path, SDK levels from `AndroidConfigExt.kt`, JVM 17, host (JVM) tests on.
 * - `commonTest` gets `kotlin("test")`.
 * - `test` runs `testAndroidHostTest`, so `./gradlew test` covers these modules.
 */
class KmpLibraryConfigPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply(plugin = "org.jetbrains.kotlin.multiplatform")
                apply(plugin = "com.android.kotlin.multiplatform.library")
            }

            extensions.configure<KotlinMultiplatformExtension> {
                androidTarget(this).apply {
                    namespace = namespaceFromPath()
                    compileSdk = COMPILE_SDK
                    minSdk = MIN_SDK
                    // Android resources and assets (src/androidMain/res, src/androidMain/assets) are off
                    // by default in AGP's KMP plugin; turn them on, and into the host tests for
                    // Robolectric, only in modules that have them. Compose Multiplatform resources
                    // (src/commonMain/composeResources) are packaged as Android assets, so they count too.
                    val hasAndroidResources = file("src/androidMain/res").exists() ||
                        file("src/androidMain/assets").exists() ||
                        file("src/commonMain/composeResources").exists()
                    if (hasAndroidResources) {
                        androidResources {
                            enable = true
                        }
                    }
                    withHostTest {
                        isIncludeAndroidResources = hasAndroidResources
                    }
                    // Instrumented tests (src/androidDeviceTest), only in modules that have them.
                    if (file("src/androidDeviceTest").exists()) {
                        withDeviceTest {
                            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                        }
                    }
                    compilerOptions {
                        jvmTarget.set(JvmTarget.JVM_17)
                    }
                }

                compilerOptions {
                    allWarningsAsErrors.set(
                        providers.gradleProperty("warningsAsErrors").map { it.toBoolean() }.orElse(false),
                    )
                    freeCompilerArgs.add("-Xconsistent-data-class-copy-visibility")
                }

                // Opt-ins per source set, not as compiler flags (the flags also reach the iOS link step).
                // Only the stdlib marker here: a module that uses experimental coroutine APIs opts in
                // itself, since a marker from a library the module doesn't depend on warns as unresolved.
                sourceSets.configureEach {
                    languageSettings.optIn("kotlin.RequiresOptIn")
                }

                sourceSets.getByName("commonTest").dependencies {
                    implementation(kotlin("test"))
                }
            }

            // Design D6: keep `./gradlew test` (and CI) running the shared module's tests.
            val hostTests = tasks.matching { it.name == "testAndroidHostTest" }
            if ("test" in tasks.names) {
                tasks.named("test") { dependsOn(hostTests) }
            } else {
                tasks.register("test") {
                    group = "verification"
                    description = "Runs the Android host (JVM) tests of this multiplatform module."
                    dependsOn(hostTests)
                }
            }
        }
    }

    /**
     * The Android target that com.android.kotlin.multiplatform.library adds to the `kotlin`
     * extension. Build scripts reach it as `kotlin { android { } }`; AGP 9.1 renamed it from
     * `androidLibrary`, which is deprecated, so look it up under either name.
     */
    private fun androidTarget(kotlin: KotlinMultiplatformExtension): KotlinMultiplatformAndroidLibraryTarget {
        val extensions = (kotlin as ExtensionAware).extensions
        val target = extensions.findByName("android") ?: extensions.findByName("androidLibrary")
        return checkNotNull(target as? KotlinMultiplatformAndroidLibraryTarget) {
            "com.android.kotlin.multiplatform.library didn't register its Android target on the kotlin extension"
        }
    }

    /** `:core:foundation` → `com.darshanmakwana.expensemanager.core.foundation`, like the Android modules. */
    private fun Project.namespaceFromPath(): String = "com.darshanmakwana.expensemanager" + path.replace(':', '.').replace('-', '_')
}
