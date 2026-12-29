buildscript {
    repositories { google(); mavenCentral() }
    dependencies { classpath(libs.kotlin.gradle) }
}
plugins {
    alias(libs.plugins.android.app) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}
subprojects {
    plugins.withId("com.android.library") {
        extensions.configure<com.android.build.api.dsl.LibraryExtension> {
            namespace = "com.socialx.ai.${project.name}"
            compileSdk { version = release(37) { minorApiLevel = 2 } }
            defaultConfig { minSdk = 34 }
            compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
        }
        dependencies { add("testImplementation", "junit:junit:4.13.2") }
    }
}
