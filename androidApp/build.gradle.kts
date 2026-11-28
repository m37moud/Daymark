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

val releaseSigningProperties = listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
    .associateWith { key -> keystoreProperties.getProperty(key).orEmpty() }
val missingSigningKeys = releaseSigningProperties.filterValues { it.isBlank() }.keys

if (missingSigningKeys.isNotEmpty()) {
    val message = "Release packaging requires keystore.properties in the project root. " +
            "Missing required keys: ${missingSigningKeys.joinToString(", ")}."
    val requireReleaseSigning = tasks.register("requireReleaseSigning") {
        doLast {
            throw GradleException(message)
        }
    }
    // Guard the packaging tasks even when another task pulls them into the graph.
    tasks.named { it == "packageRelease" || it == "signReleaseBundle" }.configureEach {
        dependsOn(requireReleaseSigning)
    }
}

android {
    if (missingSigningKeys.isEmpty()) {
        signingConfigs {
            create("release") {
                storeFile = file(releaseSigningProperties.getValue("storeFile"))
                storePassword = releaseSigningProperties.getValue("storePassword")
                keyPassword = releaseSigningProperties.getValue("keyPassword")
                keyAlias = releaseSigningProperties.getValue("keyAlias")
            }
        }
    }

    namespace = "dev.daymark.android"
    compileSdk = 37
    defaultConfig {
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
            signingConfig = signingConfigs.findByName("release")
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
