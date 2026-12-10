import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    `kotlin-dsl`
}

group = "com.darshanmakwana.buildlogic"

// Configure the build-logic plugins to target JDK 17, the oldest JDK the build may run on
// (CI uses 17; AGP needs at least 17). Targeting a newer bytecode level makes Gradle refuse to
// load these plugins on an older JVM. Not related to what runs on device.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.firebase.crashlytics.gradlePlugin)
    compileOnly(libs.firebase.performance.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.room3.gradlePlugin)
    compileOnly(libs.compose.multiplatform.gradlePlugin)
}

gradlePlugin {
    plugins {
        create("AndroidLibraryBasicConfigPlugin") {
            id = "darshanmakwana.plugin.android.library"
            implementationClass =
                "com.darshanmakwana.buildsrc.plugins.AndroidLibraryBasicConfigPlugin"
        }
        create("AndroidAppBasicConfigPlugin") {
            id = "darshanmakwana.plugin.android.app"
            implementationClass =
                "com.darshanmakwana.buildsrc.plugins.AndroidAppBasicConfigPlugin"
        }
        create("AndroidFeatureModuleConfigPlugin") {
            id = "darshanmakwana.plugin.android.feature"
            implementationClass =
                "com.darshanmakwana.buildsrc.plugins.AndroidFeatureModuleConfigPlugin"
        }
        create("KotlinBasicConfigPlugin") {
            id = "darshanmakwana.plugin.kotlin.basic"
            implementationClass =
                "com.darshanmakwana.buildsrc.plugins.KotlinBasicConfigPlugin"
        }
        create("AndroidKoinPlugin") {
            id = "darshanmakwana.plugin.di"
            implementationClass =
                "com.darshanmakwana.buildsrc.plugins.AndroidKoinPlugin"
        }
        create("AndroidComposeConfigPlugin") {
            id = "darshanmakwana.plugin.compose"
            implementationClass =
                "com.darshanmakwana.buildsrc.plugins.AndroidComposeConfigPlugin"
        }
        create("AndroidRoomPlugin") {
            id = "darshanmakwana.plugin.room"
            implementationClass =
                "com.darshanmakwana.buildsrc.plugins.AndroidRoomPlugin"
        }
        create("KmpLibraryConfigPlugin") {
            id = "darshanmakwana.plugin.kmp.library"
            implementationClass =
                "com.darshanmakwana.buildsrc.plugins.KmpLibraryConfigPlugin"
        }
        create("KmpComposeConfigPlugin") {
            id = "darshanmakwana.plugin.kmp.compose"
            implementationClass =
                "com.darshanmakwana.buildsrc.plugins.KmpComposeConfigPlugin"
        }
        create("ReleaseConfigPlugin") {
            id = "darshanmakwana.plugin.release"
            implementationClass =
                "com.darshanmakwana.buildsrc.plugins.ReleaseConfigPlugin"
        }
    }
}
