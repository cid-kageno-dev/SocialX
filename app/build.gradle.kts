plugins { alias(libs.plugins.android.app); alias(libs.plugins.compose) }
android {
    namespace = "com.socialx.ai"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { applicationId = "com.socialx.ai"; minSdk = 34; targetSdk = 37; versionCode = 1; versionName = "0.1.0" }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    signingConfigs {
        val keystorePath = System.getenv("SOCIALX_DEBUG_KEYSTORE_PATH")
        val keystorePassword = System.getenv("SOCIALX_DEBUG_KEYSTORE_PASSWORD")
        val keyAlias = System.getenv("SOCIALX_DEBUG_KEY_ALIAS")
        val keyPassword = System.getenv("SOCIALX_DEBUG_KEY_PASSWORD")
        if (!keystorePath.isNullOrBlank() && listOf(keystorePassword, keyAlias, keyPassword).all { !it.isNullOrBlank() }) {
            create("releaseShared") {
                storeFile = file(keystorePath)
                storePassword = keystorePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
            }
        }
    }
    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.findByName("releaseShared")
        }
    }
}
dependencies {
    listOf(":core", ":ai", ":memory", ":contacts", ":chat", ":screencapture", ":ui").forEach { implementation(project(it)) }
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.saveable)
    implementation(libs.activity.compose)
    implementation(libs.nav3.runtime)
    implementation(libs.nav3.ui)
}
