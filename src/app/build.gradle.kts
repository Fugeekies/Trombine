import java.time.Duration

// Android app: screens, birthday reminders, lock and composition root.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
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
        versionCode = 1
        versionName = "0.0.0-dev"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // No release key yet: a local release build can still be installed and tried.
            signingConfig = signingConfigs.getByName("debug")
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
