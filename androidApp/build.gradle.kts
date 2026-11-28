import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("keystore.properties")
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use(keystoreProperties::load)
}

fun Properties.requiredValue(key: String): String? =
    getProperty(key)?.takeIf { it.isNotBlank() }

val requestedTasks = gradle.startParameter.taskNames.map(String::lowercase)
val isReleaseTaskRequested = requestedTasks.any { taskName ->
    "release" in taskName
}

val releaseStoreFile = keystoreProperties.requiredValue("storeFile")
val releaseStorePassword = keystoreProperties.requiredValue("storePassword")
val releaseKeyAlias = keystoreProperties.requiredValue("keyAlias")
val releaseKeyPassword = keystoreProperties.requiredValue("keyPassword")


val hasReleaseSigning = listOf(
    releaseStoreFile,
    releaseStorePassword,
    releaseKeyAlias,
    releaseKeyPassword
).all { it != null }

if (isReleaseTaskRequested) {
    if (!keystorePropertiesFile.exists()) {
        throw GradleException(
            "Release signing requires ${keystorePropertiesFile.name} in the project root. " +
                    "Add storeFile, storePassword, keyAlias, and keyPassword before running a release task."
        )
    }
    val missingKeys = buildList {
        if (releaseStoreFile == null) add("storeFile")
        if (releaseStorePassword == null) add("storePassword")
        if (releaseKeyAlias == null) add("keyAlias")
        if (releaseKeyPassword == null) add("keyPassword")
    }

    if (missingKeys.isNotEmpty()) {
        throw GradleException(
            "Release signing is incomplete in ${keystorePropertiesFile.name}. " +
                    "Missing required keys: ${missingKeys.joinToString(", ")}."
        )
    }
}


android {
    if (hasReleaseSigning) {
        signingConfigs {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyPassword = releaseKeyPassword
                keyAlias = releaseKeyAlias
            }
        }
    }

    namespace = "dev.daymark.android"
    compileSdk = 37
    defaultConfig {
        signingConfig = signingConfigs.getByName("release")
        applicationId = "dev.daymark.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
//            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    bundle { language { enableSplit = false } }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}
dependencies {
    implementation(project(":shared"))
    implementation(libs.splashscreen)
    implementation(libs.activity.compose)
    implementation(libs.coroutines.core)
    implementation(libs.ktor.core)
    implementation(libs.play.auth)
    implementation(libs.credentials)
    implementation(libs.credentials.google)
    implementation(libs.compose.runtime)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.ui.tooling.preview.android)
    debugImplementation(libs.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)
    implementation(libs.glance.appwidget)
    implementation(libs.work.runtime)
    implementation(libs.room.runtime)
    implementation(libs.datetime)
    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.kotlin.test.junit)
    androidTestImplementation(libs.compose.ui.test)
    androidTestImplementation(libs.work.testing)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.test.ext.junit)
}
