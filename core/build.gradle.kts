plugins { alias(libs.plugins.android.library); alias(libs.plugins.ksp); alias(libs.plugins.room) }
android { defaultConfig { testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" } }
room3 { schemaDirectory("$projectDir/schemas") }
dependencies {
    api(libs.room.runtime)
    implementation(libs.sqlite.bundled)
    implementation(libs.datastore)
    ksp(libs.room.compiler)
    androidTestImplementation(libs.test.ext)
    androidTestImplementation(libs.test.runner)
}
