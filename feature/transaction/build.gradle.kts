plugins {
    id("darshanmakwana.plugin.android.feature")
    id("darshanmakwana.plugin.kotlin.basic")
    id("darshanmakwana.plugin.compose")
    id("darshanmakwana.plugin.di")
}

android {
    namespace = "com.darshanmakwana.expensemanager.feature.transaction"
}

dependencies {
    implementation(project(":core:settings"))

    implementation(project(":feature:account"))
    implementation(project(":feature:filter"))

    // On-device OCR for receipts. The model comes from Google Play services (shared, ~260 KB in
    // the app instead of ~11 MB of bundled native code); it still runs on the phone, offline.
    implementation(libs.google.mlkit.text.recognition)
    // Receipt camera: Google's scanner UI (crop, clean-up); no CAMERA permission needed.
    implementation(libs.google.mlkit.document.scanner)
    // Checks Play services and downloads the scanner module before opening it (ReceiptScanner.kt).
    implementation(libs.google.play.services.base)
}
