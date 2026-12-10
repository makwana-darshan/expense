import java.util.Base64

plugins {
    // Kotlin Multiplatform: Android + iOS (OpenSpec change make-core-data-multiplatform).
    id("darshanmakwana.plugin.kmp.library")
    // @Serializable DTOs for the bundled countries.json (replaced Gson).
    kotlin("plugin.serialization")
}

// The recorded backup fixtures (src/commonTest/resources/backup-fixtures, OpenSpec change
// make-backup-format-multiplatform, design D1) as Base64 constants, so the tests can read them on
// the iOS simulator too, which can't read repository files.
val backupFixturesDir = file("src/commonTest/resources/backup-fixtures")
val generateBackupFixtures by tasks.registering {
    val input = backupFixturesDir
    val output = layout.buildDirectory.dir("generated/backupFixtures/kotlin")
    inputs.dir(input).optional()
    outputs.dir(output)
    doLast {
        val files = input.listFiles()?.filter { it.isFile }?.sortedBy { it.name }.orEmpty()
        val entries = files.joinToString("") { file ->
            "        \"${file.name}\" to \"${Base64.getEncoder().encodeToString(file.readBytes())}\",\n"
        }
        val target = output.get().file("com/darshanmakwana/expensemanager/core/data/repository/backup/BackupFixtures.kt").asFile
        target.parentFile.mkdirs()
        target.writeText(
            "package com.darshanmakwana.expensemanager.core.data.repository.backup\n\n" +
                "import kotlin.io.encoding.Base64\n" +
                "import kotlin.io.encoding.ExperimentalEncodingApi\n\n" +
                "// Generated from src/commonTest/resources/backup-fixtures by :core:data:generateBackupFixtures.\n" +
                "internal object BackupFixtures {\n" +
                "    private val base64 = mapOf<String, String>(\n" + entries + "    )\n\n" +
                "    val names: Set<String> get() = base64.keys\n\n" +
                "    @OptIn(ExperimentalEncodingApi::class)\n" +
                "    fun bytes(name: String): ByteArray = Base64.decode(requireNotNull(base64[name]) { \"No backup fixture \$name: record them first\" })\n" +
                "}\n",
        )
    }
}

// Lint reads the sources, including the generated folders, so it waits for the tasks.
tasks.matching { it.name.startsWith("lint") || it.name.endsWith("LintModel") }.configureEach {
    dependsOn(generateBackupFixtures)
}

// BackupFixtureRecording: where to write and -PrecordBackupFixtures=true to (re-)record.
tasks.withType<Test>().configureEach {
    systemProperty("backupFixturesDir", backupFixturesDir.absolutePath)
    systemProperty("recordBackupFixtures", providers.gradleProperty("recordBackupFixtures").getOrElse("false"))
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:repository"))
            implementation(project(":core:foundation"))
            implementation(project(":core:datastore"))
            implementation(project(":core:database"))
            implementation(project(":core:settings"))
            implementation(libs.room3.runtime)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            // Backup encryption on every platform (design D2).
            implementation(libs.cryptography.core)
            implementation(libs.cryptography.provider.optimal)
            // The shared Koin module (OpenSpec change wire-koin-for-ios).
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
        }
        // runTest for the iOS round-trip test (the JVM tests get it through core:testing too).
        commonTest {
            kotlin.srcDir(generateBackupFixtures)
            // Export test transactions, shared with the device tests (which don't see commonTest).
            kotlin.srcDir("src/exportTestData/kotlin")
            dependencies {
                implementation(libs.kotlinx.coroutines.test)
            }
        }
        getByName("androidMain").dependencies {
            implementation(project(":core:common"))

            implementation(libs.androidx.appcompat)
            implementation(libs.androidx.core.ktx)
            implementation(libs.kotlinx.coroutines.android)

            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.auth)
            implementation(libs.firebase.config)
            implementation(libs.firebase.analytics)
            implementation(libs.firebase.crashlytics)
            implementation(libs.firebase.firestore)

            implementation(libs.androidx.dataStore.preference)
            implementation(libs.google.android.play.review)
            // Drive: a token for the scheduled upload (no screen) comes from the same authorization client.
            implementation(libs.google.play.services.auth)
            implementation(libs.androidx.exifinterface)

            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.android)
        }
        // Robolectric and JVM tests. core:testing's Compose test libraries take their versions
        // from the Compose BOM, which core:testing only declares as implementation.
        getByName("androidHostTest") {
            // The pinned previous backup and export implementations (design D1 of
            // make-backup-format-multiplatform and make-export-multiplatform), for the JVM and
            // device tests. opencsv is only needed by the legacy CSV exporter.
            kotlin.srcDir("src/legacyBackup/kotlin")
            kotlin.srcDir("src/legacyExport/kotlin")
            // The previous date-range repository (make-date-range-filter-multiplatform, design D1).
            kotlin.srcDir("src/legacyDateRange/kotlin")
            dependencies {
                implementation(libs.opencsv)
                implementation(project(":core:testing"))
                implementation(project.dependencies.platform(libs.androidx.compose.bom))
                implementation(libs.robolectric)
            }
        }
        // BackupCompatibilityTest: the shared cipher against the previous one with Android's own
        // crypto providers: ./gradlew :core:data:connectedAndroidDeviceTest
        getByName("androidDeviceTest") {
            kotlin.srcDir("src/legacyBackup/kotlin")
            kotlin.srcDir("src/legacyExport/kotlin")
            kotlin.srcDir("src/exportTestData/kotlin")
            dependencies {
                implementation(libs.opencsv)
                implementation(libs.androidx.test.runner)
                implementation(libs.androidx.test.ext)
            }
        }
    }
}
