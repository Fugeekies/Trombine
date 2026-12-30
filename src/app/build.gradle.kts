import java.time.Duration

// Android app: screens, birthday reminders, lock and composition root.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// Version of a release, given by release.yml (`-Ptrombine.version=1.2.3`); none for a local build.
val releaseVersion: String? = providers.gradleProperty("trombine.version").orNull

/** "1.2.3" → 10203 (minor and patch below 100). */
fun versionCodeOf(version: String): Int {
    val (major, minor, patch) = version.split('.').map(String::toInt)
    require(minor < 100 && patch < 100) { "Version $version: minor and patch must stay below 100" }
    return major * 10_000 + minor * 100 + patch
}

android {
    namespace = "io.github.fugeekies.trombine"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "io.github.fugeekies.trombine"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // Always growing from one release to the next, so Android installs it over the old one.
        versionCode = releaseVersion?.let(::versionCodeOf) ?: 1
        versionName = releaseVersion ?: "0.0.0-dev"
    }

    // The stable release key, from the repository secrets in release.yml, never in the code.
    val keystore = providers.environmentVariable("ANDROID_KEYSTORE_FILE").orNull
    signingConfigs {
        if (keystore != null) {
            create("release") {
                storeFile = file(keystore)
                storePassword = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD").get()
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // Without the release key, a local build is signed with the debug key, to be installed and tried.
            // release.yml stops before building when the key is missing.
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    androidResources {
        // On Android 13 and later, the language of Trombine alone can be chosen in the settings of the phone.
        generateLocaleConfig = true
        // Without the many languages of the libraries, Android goes on to the second language of the phone when it is one of ours.
        localeFilters += listOf("en", "fr", "de", "it", "es")
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            it.maxHeapSize = "2g"
            it.maxParallelForks = 2
            // A failed search in a screen test can print for ever: better a clear failure.
            it.timeout = Duration.ofMinutes(8)
            // Where the screen tests write their pictures, to compare them with the mock-ups.
            it.systemProperty("trombine.screens", layout.buildDirectory.dir("screens").get().asFile.path)
        }
    }

    lint {
        warningsAsErrors = false
        abortOnError = true
    }
}

kotlin {
    jvmToolchain(libs.versions.jvm.get().toInt())
}

dependencies {
    implementation(projects.domain)
    implementation(projects.data)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.work)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    debugImplementation(libs.compose.ui.test.manifest)
}
