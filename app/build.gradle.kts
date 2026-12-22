import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

fun buildConfigString(value: String): String {
    require(value.none { it.isISOControl() }) { "Supabase build settings must be single-line values." }
    return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
}

android {
    namespace = "com.sikap.reviewer"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.sikap.reviewer"
        minSdk = 26
        targetSdk = 37
        versionCode = 3
        versionName = "0.5.0-beta.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        val urlEnv = providers.environmentVariable("SIKAP_SUPABASE_URL")
        val keyEnv = providers.environmentVariable("SIKAP_SUPABASE_PUBLISHABLE_KEY")
        // Never combine a CI project URL with a local project's key.
        val local = Properties()
        if (!urlEnv.isPresent && !keyEnv.isPresent) {
            val file = rootProject.file("local.properties")
            if (file.isFile) file.inputStream().use { local.load(it) }
        }
        val supabaseUrl = (urlEnv.orNull ?: local.getProperty("SIKAP_SUPABASE_URL", "")).trim()
        val supabaseKey = (keyEnv.orNull ?: local.getProperty("SIKAP_SUPABASE_PUBLISHABLE_KEY", "")).trim()
        require(supabaseKey.isEmpty() || supabaseKey.startsWith("sb_publishable_")) {
            "Use a Supabase publishable key. Keep server credentials off the Android build."
        }
        buildConfigField("String", "SUPABASE_URL", buildConfigString(supabaseUrl))
        buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", buildConfigString(supabaseKey))
    }

    buildTypes {
        release {
            // Keep the release-signed beta alongside debug-signed alpha installs.
            applicationIdSuffix = ".beta"
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

ksp {
    arg("room.schemaLocation", file("schemas").absolutePath)
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.icons)
    implementation(libs.compose.ui)
    implementation(libs.navigation.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.datastore.preferences)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.ktor.android)
    ksp(libs.room.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.compose.test.manifest)
}
